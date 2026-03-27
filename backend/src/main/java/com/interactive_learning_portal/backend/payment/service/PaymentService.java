package com.interactive_learning_portal.backend.payment.service;

import com.interactive_learning_portal.backend.authnotes.entity.Parent;
import com.interactive_learning_portal.backend.authnotes.entity.Student;
import com.interactive_learning_portal.backend.authnotes.repository.ParentRepository;
import com.interactive_learning_portal.backend.authnotes.repository.ParentStudentMappingRepository;
import com.interactive_learning_portal.backend.authnotes.repository.StudentRepository;
import com.interactive_learning_portal.backend.coursemanagement.entity.Course;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseBundleRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseRepository;
import com.interactive_learning_portal.backend.payment.config.RazorpayConfig;
import com.interactive_learning_portal.backend.payment.dto.*;
import com.interactive_learning_portal.backend.payment.entity.*;
import com.interactive_learning_portal.backend.payment.exception.PaymentException;
import com.interactive_learning_portal.backend.payment.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class
PaymentService {

    private final PaymentOrderRepository            paymentOrderRepository;
    private final PaymentRepository                 paymentRepository;
    private final StudentPurchaseRepository         studentPurchaseRepository;
    private final InvoiceMetadataRepository         invoiceMetadataRepository;
    private final StudentRepository                 studentRepository;
    private final CourseRepository                  courseRepository;
    private final CourseBundleRepository            courseBundleRepository;
    private final RazorpayService                   razorpayService;
    private final RazorpayConfig                    razorpayConfig;

    // Your existing repos — no modifications needed to those files
    private final ParentRepository                  parentRepository;
    private final ParentStudentMappingRepository    parentStudentMappingRepository;

    private static final DateTimeFormatter DISPLAY_FMT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    // Thread-safe counter for invoice number generation
    private static final AtomicLong INVOICE_COUNTER =
            new AtomicLong(System.currentTimeMillis() % 1_000_000L);

    @Value("${razorpay.order.expiry.minutes:30}")
    private int orderExpiryMinutes;

    // =========================================================
    // 1. CREATE ORDER
    // =========================================================

    /**
     * Student clicks "Buy Now".
     * Resolves student from JWT userId, creates Razorpay order, persists PaymentOrder.
     */
    @Transactional
    public CreateOrderResponse createOrder(Long userId, CreateOrderRequest request) {

        // Resolve student from user_id extracted from JWT
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new PaymentException("STUDENT_NOT_FOUND",
                        "No student profile found for this account"));

        // Validate course
        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new PaymentException("COURSE_NOT_FOUND",
                        "Course not found"));

        if (!Boolean.TRUE.equals(course.getIsActive())) {
            throw new PaymentException("COURSE_INACTIVE",
                    "This course is not available for purchase");
        }

        // Prevent duplicate active purchase
        long alreadyPurchased = studentPurchaseRepository
                .hasActivePurchaseForCourse(student.getId(), course.getId());
        if (alreadyPurchased > 0) {
            throw new PaymentException("ALREADY_PURCHASED",
                    "You already have active access to this course");
        }

        // Cancel any stale CREATED orders for same student+course (prevents ghost orders)
        List<PaymentOrder> pendingOrders = paymentOrderRepository
                .findPendingOrdersForStudentAndCourse(student.getId(), course.getId());
        if (!pendingOrders.isEmpty()) {
            pendingOrders.forEach(po -> po.setStatus(PaymentOrder.OrderStatus.CANCELLED));
            paymentOrderRepository.saveAll(pendingOrders);
            log.info("Cancelled {} stale order(s) | studentId={} courseId={}",
                    pendingOrders.size(), student.getId(), course.getId());
        }

        // Validate price
        BigDecimal amount = course.getPrice();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new PaymentException("INVALID_PRICE", "Course price is invalid");
        }

        // Create Razorpay order
        String receiptId = "rcpt_" + student.getId() + "_" + course.getId()
                + "_" + System.currentTimeMillis();
        com.razorpay.Order rzpOrder =
                razorpayService.createRazorpayOrder(amount, "INR", receiptId);
        String razorpayOrderId = rzpOrder.get("id");

        // Persist PaymentOrder
        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setStudent(student);
        paymentOrder.setCourse(course);
        paymentOrder.setRazorpayOrderId(razorpayOrderId);
        paymentOrder.setAmount(amount);
        paymentOrder.setCurrency("INR");
        paymentOrder.setStatus(PaymentOrder.OrderStatus.CREATED);
        paymentOrder.setExpiresAt(LocalDateTime.now().plusMinutes(orderExpiryMinutes));

        PaymentOrder saved = paymentOrderRepository.save(paymentOrder);
        log.info("PaymentOrder created | internalId={} rzpOrderId={} studentId={} courseId={}",
                saved.getId(), razorpayOrderId, student.getId(), course.getId());

        return CreateOrderResponse.builder()
                .internalOrderId(saved.getId())
                .razorpayOrderId(razorpayOrderId)
                .amountInPaise(amount.multiply(BigDecimal.valueOf(100)).longValue())
                .currency("INR")
                .courseTitle(course.getTitle())
                .keyId(razorpayConfig.getKeyId())
                .build();
    }

    // =========================================================
    // 2. VERIFY PAYMENT
    // =========================================================

    /**
     * Called by frontend immediately after Razorpay checkout succeeds.
     * Primary payment processing path.
     */
    @Transactional
    public PaymentResponse verifyPayment(Long userId, VerifyPaymentRequest request) {

        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new PaymentException("STUDENT_NOT_FOUND",
                        "No student profile found for this account"));

        PaymentOrder paymentOrder = paymentOrderRepository
                .findByRazorpayOrderId(request.getRazorpayOrderId())
                .orElseThrow(() -> new PaymentException("ORDER_NOT_FOUND",
                        "Payment order not found"));

        // Ownership check
        if (!paymentOrder.getStudent().getId().equals(student.getId())) {
            log.warn("Ownership violation | userId={} orderId={}", userId, paymentOrder.getId());
            throw new PaymentException("UNAUTHORIZED_ORDER",
                    "You are not authorized to verify this order");
        }

        // Expired order check
        if (paymentOrder.getExpiresAt() != null
                && paymentOrder.getExpiresAt().isBefore(LocalDateTime.now())) {
            paymentOrder.setStatus(PaymentOrder.OrderStatus.EXPIRED);
            paymentOrderRepository.save(paymentOrder);
            throw new PaymentException("ORDER_EXPIRED",
                    "This payment order has expired. Please create a new one");
        }

        // Idempotency — already fully processed
        if (paymentOrder.getStatus() == PaymentOrder.OrderStatus.PAID) {
            log.info("Order already paid | orderId={}", paymentOrder.getId());
            return studentPurchaseRepository.findByOrderId(paymentOrder.getId())
                    .map(sp -> PaymentResponse.builder()
                            .status("SUCCESS")
                            .message("Payment already processed")
                            .purchaseId(sp.getId())
                            .courseTitle(sp.getCourse().getTitle())
                            .expiryDate(sp.getExpiryDate() != null
                                    ? sp.getExpiryDate().format(DISPLAY_FMT) : "Lifetime")
                            .build())
                    .orElseGet(() -> PaymentResponse.builder()
                            .status("SUCCESS")
                            .message("Payment already processed")
                            .build());
        }

        // Verify Razorpay signature — primary fraud gate
        boolean signatureValid = razorpayService.verifyPaymentSignature(
                request.getRazorpayOrderId(),
                request.getRazorpayPaymentId(),
                request.getRazorpaySignature());

        if (!signatureValid) {
            recordFailedPayment(paymentOrder, request.getRazorpayPaymentId(),
                    request.getRazorpaySignature(), "INVALID_SIGNATURE: Possible fraud attempt");
            paymentOrder.setStatus(PaymentOrder.OrderStatus.FAILED);
            paymentOrderRepository.save(paymentOrder);
            log.error("Invalid signature | orderId={} paymentId={} studentId={}",
                    paymentOrder.getId(), request.getRazorpayPaymentId(), student.getId());
            throw new PaymentException("INVALID_SIGNATURE",
                    "Payment verification failed. Invalid signature");
        }

        // Idempotency — razorpayPaymentId already recorded
        if (paymentRepository.existsByRazorpayPaymentId(request.getRazorpayPaymentId())) {
            log.warn("Duplicate razorpayPaymentId | {}", request.getRazorpayPaymentId());
            return studentPurchaseRepository.findByOrderId(paymentOrder.getId())
                    .map(sp -> PaymentResponse.builder()
                            .status("SUCCESS")
                            .message("Payment already recorded")
                            .purchaseId(sp.getId())
                            .courseTitle(sp.getCourse().getTitle())
                            .build())
                    .orElseGet(() -> PaymentResponse.builder()
                            .status("SUCCESS")
                            .message("Payment already recorded")
                            .build());
        }

        // Persist Payment record
        Payment payment = new Payment();
        payment.setOrder(paymentOrder);
        payment.setRazorpayPaymentId(request.getRazorpayPaymentId());
        payment.setRazorpaySignature(request.getRazorpaySignature()); // kept for audit/dispute
        payment.setAmount(paymentOrder.getAmount());
        payment.setStatus(Payment.PaymentStatus.SUCCESS);
        payment.setPaymentTime(LocalDateTime.now());
        payment.setWebhookVerified(false);
        Payment savedPayment = paymentRepository.save(payment);

        // Mark order PAID
        paymentOrder.setStatus(PaymentOrder.OrderStatus.PAID);
        paymentOrderRepository.save(paymentOrder);

        // Grant course access (bundles expanded inside)
        List<StudentPurchase> purchases = grantCourseAccess(
                student, paymentOrder.getCourse(), savedPayment, paymentOrder);

        StudentPurchase primary = purchases.get(0);
        InvoiceMetadata invoice = generateAndSaveInvoice(primary);

        log.info("Payment verified | orderId={} paymentId={} studentId={} courseId={}",
                paymentOrder.getId(), savedPayment.getId(),
                student.getId(), paymentOrder.getCourse().getId());

        return PaymentResponse.builder()
                .status("SUCCESS")
                .message("Payment successful! Course access granted.")
                .purchaseId(primary.getId())
                .invoiceNumber(invoice.getInvoiceNumber())
                .courseTitle(paymentOrder.getCourse().getTitle())
                .expiryDate(primary.getExpiryDate() != null
                        ? primary.getExpiryDate().format(DISPLAY_FMT) : "Lifetime")
                .build();
    }

    // =========================================================
    // 3. HANDLE WEBHOOK
    // =========================================================

    /**
     * Razorpay calls this asynchronously.
     * Safety net for cases where frontend verifyPayment() was missed.
     * Fully idempotent.
     */
    @Transactional
    public void handleWebhook(String rawBody, String webhookSignature,
                              WebhookPayload payload) {

        if (!razorpayService.verifyWebhookSignature(rawBody, webhookSignature)) {
            log.error("Webhook signature FAILED — possible spoofed request");
            throw new PaymentException("INVALID_WEBHOOK_SIGNATURE",
                    "Webhook signature invalid");
        }

        String event = payload.getEvent();
        log.info("Webhook received | event={}", event);

        if (payload.getPayload() == null
                || payload.getPayload().getPayment() == null
                || payload.getPayload().getPayment().getEntity() == null) {
            log.warn("Webhook payload missing payment entity | event={}", event);
            return;
        }

        WebhookPayload.PaymentItem item = payload.getPayload().getPayment().getEntity();
        String razorpayPaymentId = item.getId();
        String razorpayOrderId   = item.getOrderId();

        if (razorpayPaymentId == null || razorpayOrderId == null) {
            log.warn("Webhook missing paymentId or orderId | event={}", event);
            return;
        }

        switch (event) {
            case "payment.captured" ->
                    handlePaymentCaptured(razorpayOrderId, razorpayPaymentId, item);
            case "payment.failed" ->
                    handlePaymentFailed(razorpayOrderId, razorpayPaymentId, item);
            default ->
                    log.info("Unhandled webhook event: {}", event);
        }
    }

    // =========================================================
    // 4. GENERATE INVOICE
    // =========================================================

    /**
     * Returns invoice for an order.
     * Authorized for: the student who bought it, OR a parent linked to that student.
     */
    public InvoiceResponse generateInvoice(Long orderId, Long userId) {

        PaymentOrder order = paymentOrderRepository.findByIdWithDetails(orderId)
                .orElseThrow(() -> new PaymentException("ORDER_NOT_FOUND", "Order not found"));

        Student student = order.getStudent();

        // Authorization check
        boolean isStudent = student.getUser() != null
                && student.getUser().getId().equals(userId);
        boolean isParent  = isParentOfStudent(userId, student.getId());

        if (!isStudent && !isParent) {
            throw new PaymentException("UNAUTHORIZED",
                    "You are not authorized to view this invoice");
        }

        StudentPurchase purchase = studentPurchaseRepository.findByOrderId(orderId)
                .orElseThrow(() -> new PaymentException("PURCHASE_NOT_FOUND",
                        "No completed purchase found for this order"));

        InvoiceMetadata invoice = invoiceMetadataRepository
                .findByPurchaseId(purchase.getId())
                .orElseGet(() -> generateAndSaveInvoice(purchase));

        Payment payment = purchase.getPayment();
        Course  course  = purchase.getCourse();

        return InvoiceResponse.builder()
                .invoiceNumber(invoice.getInvoiceNumber())
                .invoiceDate(invoice.getInvoiceDate().format(DISPLAY_FMT))
                .billingName(invoice.getBillingName())
                .billingEmail(invoice.getBillingEmail())
                .courseTitle(course.getTitle())
                .courseThumbnail(course.getThumbnailUrl())
                .examName(course.getExam()       != null ? course.getExam().getName()       : null)
                .subjectName(course.getSubject() != null ? course.getSubject().getName()    : null)
                .studentName(student.getUser()   != null ? student.getUser().getFullName()  : null)
                .studentEmail(student.getUser()  != null ? student.getUser().getEmail()     : null)
                .purchaseDate(purchase.getPurchaseDate().format(DISPLAY_FMT))
                .expiryDate(purchase.getExpiryDate() != null
                        ? purchase.getExpiryDate().format(DISPLAY_FMT) : "Lifetime")
                .accessType(purchase.getAccessType().name())
                .amountFormatted(formatAmount(purchase.getAmountPaid()))
                .taxAmountFormatted(formatAmount(invoice.getTaxAmount()))
                .totalAmountFormatted(formatAmount(invoice.getTotalAmount()))
                .paymentMethod(payment.getPaymentMethod())
                .razorpayPaymentId(payment.getRazorpayPaymentId())
                .razorpayOrderId(order.getRazorpayOrderId())
                .build();
    }

    // =========================================================
    // 5. PARENT VIEW — children's purchases
    // =========================================================

    /**
     * Returns all active purchases for all students linked to this parent.
     *
     * Uses your existing:
     *   - ParentRepository.findByUserId()          → parent.user is a User entity (@OneToOne)
     *   - ParentStudentMappingRepository.findStudentIdsByParentId() → List<Long>
     */
    public List<ChildPurchaseView> getChildPurchasesForParent(Long userId) {

        // parentRepository.findByUserId() uses JOIN FETCH p.user — fully loaded
        Parent parent = parentRepository.findByUserId(userId)
                .orElseThrow(() -> new PaymentException("PARENT_NOT_FOUND",
                        "No parent profile found for this account"));

        // findStudentIdsByParentId uses plain psm.studentId (Long) from your existing entity
        List<Long> studentIds = parentStudentMappingRepository
                .findStudentIdsByParentId(parent.getId());

        if (studentIds.isEmpty()) {
            log.info("No children linked to parentId={}", parent.getId());
            return List.of();
        }

        List<StudentPurchase> purchases = studentPurchaseRepository
                .findActiveByStudentIds(studentIds);

        return purchases.stream().map(sp -> {
            String invoiceNumber = invoiceMetadataRepository
                    .findByPurchaseId(sp.getId())
                    .map(InvoiceMetadata::getInvoiceNumber)
                    .orElse(null);

            Course  course  = sp.getCourse();
            Student student = sp.getStudent();

            return ChildPurchaseView.builder()
                    .studentId(student.getId())
                    .studentName(student.getUser()  != null
                            ? student.getUser().getFullName() : "N/A")
                    .studentEmail(student.getUser() != null
                            ? student.getUser().getEmail()    : "N/A")
                    .courseId(course.getId())
                    .courseTitle(course.getTitle())
                    .courseThumbnail(course.getThumbnailUrl())
                    .examName(course.getExam()       != null ? course.getExam().getName()    : null)
                    .subjectName(course.getSubject() != null ? course.getSubject().getName() : null)
                    .purchaseId(sp.getId())
                    .purchaseDate(sp.getPurchaseDate().format(DISPLAY_FMT))
                    .expiryDate(sp.getExpiryDate() != null
                            ? sp.getExpiryDate().format(DISPLAY_FMT) : "Lifetime")
                    .isActive(sp.getIsActive())
                    .accessType(sp.getAccessType().name())
                    .amountPaid(formatAmount(sp.getAmountPaid()))
                    .currency(sp.getCurrency())
                    .invoiceNumber(invoiceNumber)
                    .build();
        }).collect(Collectors.toList());
    }

    // =========================================================
    // PRIVATE HELPERS
    // =========================================================

    /**
     * Grants access to the purchased course.
     * If it's a bundle course, also grants BUNDLE access to each included sub-course.
     */
    private List<StudentPurchase> grantCourseAccess(Student student, Course course,
                                                    Payment payment, PaymentOrder order) {
        List<StudentPurchase> created = new ArrayList<>();

        // Primary purchase — the course the student actually bought
        created.add(createStudentPurchase(student, course, payment, order,
                StudentPurchase.AccessType.DIRECT));

        // Bundle expansion
        List<Long> includedIds = courseBundleRepository
                .findIncludedCourseIdsByBundleCourseId(course.getId());

        for (Long includedId : includedIds) {
            courseRepository.findById(includedId).ifPresent(includedCourse -> {
                long alreadyHas = studentPurchaseRepository
                        .hasActivePurchaseForCourse(student.getId(), includedCourse.getId());
                if (alreadyHas == 0) {
                    created.add(createStudentPurchase(student, includedCourse, payment, order,
                            StudentPurchase.AccessType.BUNDLE));
                    log.info("Bundle access granted | studentId={} courseId={}",
                            student.getId(), includedId);
                }
            });
        }

        return created;
    }

    /**
     * Builds and saves one StudentPurchase.
     * Expiry = now + course.validityDays; null validityDays = lifetime access.
     */
    private StudentPurchase createStudentPurchase(Student student, Course course,
                                                  Payment payment, PaymentOrder order,
                                                  StudentPurchase.AccessType accessType) {
        StudentPurchase sp = new StudentPurchase();
        sp.setStudent(student);
        sp.setCourse(course);
        sp.setPayment(payment);
        sp.setOrder(order);
        sp.setPurchaseDate(LocalDateTime.now());
        sp.setAmountPaid(order.getAmount());
        sp.setCurrency(order.getCurrency());
        sp.setIsActive(true);
        sp.setAccessType(accessType);
        sp.setExpiryDate(
                (course.getValidityDays() != null && course.getValidityDays() > 0)
                        ? LocalDateTime.now().plusDays(course.getValidityDays())
                        : null  // null = lifetime
        );

        StudentPurchase saved = studentPurchaseRepository.save(sp);
        log.info("StudentPurchase created | id={} studentId={} courseId={} type={} expiry={}",
                saved.getId(), student.getId(), course.getId(), accessType,
                saved.getExpiryDate() != null ? saved.getExpiryDate() : "LIFETIME");
        return saved;
    }

    /**
     * Generates and persists an invoice. Idempotent — returns existing if already created.
     */
    @Transactional
    public InvoiceMetadata generateAndSaveInvoice(StudentPurchase purchase) {
        return invoiceMetadataRepository.findByPurchaseId(purchase.getId())
                .orElseGet(() -> {
                    Student student = purchase.getStudent();

                    // student.getUser() is a @ManyToOne/OneToOne to User in your existing Student entity
                    String billingName  = student.getUser() != null
                            ? student.getUser().getFullName() : "N/A";
                    String billingEmail = student.getUser() != null
                            ? student.getUser().getEmail()    : "N/A";

                    InvoiceMetadata inv = new InvoiceMetadata();
                    inv.setPurchase(purchase);
                    inv.setInvoiceNumber(generateInvoiceNumber());
                    inv.setInvoiceDate(LocalDateTime.now());
                    inv.setBillingName(billingName);
                    inv.setBillingEmail(billingEmail);
                    inv.setSubtotal(purchase.getAmountPaid());
                    inv.setTaxAmount(BigDecimal.ZERO);       // extend for GST if needed later
                    inv.setTotalAmount(purchase.getAmountPaid());

                    InvoiceMetadata saved = invoiceMetadataRepository.save(inv);
                    log.info("Invoice generated | {} purchaseId={}",
                            saved.getInvoiceNumber(), purchase.getId());
                    return saved;
                });
    }

    // ── Webhook sub-handlers ──────────────────────────────────────────────

    private void handlePaymentCaptured(String razorpayOrderId, String razorpayPaymentId,
                                       WebhookPayload.PaymentItem item) {
        // Idempotency — already webhook-verified
        if (paymentRepository.findWebhookVerifiedPayment(razorpayPaymentId).isPresent()) {
            log.info("Webhook already processed | razorpayPaymentId={}", razorpayPaymentId);
            return;
        }

        PaymentOrder order = paymentOrderRepository
                .findByRazorpayOrderId(razorpayOrderId).orElse(null);
        if (order == null) {
            log.error("Webhook: order not found | razorpayOrderId={}", razorpayOrderId);
            return;
        }

        // verifyPayment() already ran — just stamp webhookVerified + enrich method details
        Optional<Payment> existingSuccess =
                paymentRepository.findSuccessfulPaymentByOrderId(order.getId());

        if (existingSuccess.isPresent()) {
            Payment p = existingSuccess.get();
            p.setWebhookVerified(true);
            if (item.getMethod() != null) p.setPaymentMethod(item.getMethod());
            if (item.getBank()   != null) p.setBank(item.getBank());
            if (item.getWallet() != null) p.setWallet(item.getWallet());
            if (item.getVpa()    != null) p.setVpa(item.getVpa());
            paymentRepository.save(p);
            log.info("Webhook: webhookVerified=true stamped | paymentId={}", p.getId());
            return;
        }

        // Safety net: verifyPayment() never ran — process the full flow now
        log.warn("Webhook safety-net triggered | razorpayPaymentId={}", razorpayPaymentId);

        BigDecimal amount = item.getAmount() != null
                ? BigDecimal.valueOf(item.getAmount()).divide(BigDecimal.valueOf(100))
                : order.getAmount();

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setRazorpayPaymentId(razorpayPaymentId);
        payment.setAmount(amount);
        payment.setStatus(Payment.PaymentStatus.SUCCESS);
        payment.setPaymentTime(LocalDateTime.now());
        payment.setPaymentMethod(item.getMethod());
        payment.setBank(item.getBank());
        payment.setWallet(item.getWallet());
        payment.setVpa(item.getVpa());
        payment.setWebhookVerified(true);
        Payment savedPayment = paymentRepository.save(payment);

        order.setStatus(PaymentOrder.OrderStatus.PAID);
        paymentOrderRepository.save(order);

        List<StudentPurchase> purchases = grantCourseAccess(
                order.getStudent(), order.getCourse(), savedPayment, order);
        generateAndSaveInvoice(purchases.get(0));

        log.info("Webhook safety-net complete | orderId={} paymentId={}",
                order.getId(), savedPayment.getId());
    }

    private void handlePaymentFailed(String razorpayOrderId, String razorpayPaymentId,
                                     WebhookPayload.PaymentItem item) {
        PaymentOrder order = paymentOrderRepository
                .findByRazorpayOrderId(razorpayOrderId).orElse(null);
        if (order == null) {
            log.warn("Webhook failed: order not found | razorpayOrderId={}", razorpayOrderId);
            return;
        }

        if (paymentRepository.existsByRazorpayPaymentId(razorpayPaymentId)) {
            log.info("Webhook failed: already recorded | razorpayPaymentId={}", razorpayPaymentId);
            return;
        }

        recordFailedPayment(order, razorpayPaymentId, null,
                item.getErrorDescription() != null
                        ? item.getErrorDescription() : "Payment failed via webhook");

        if (order.getStatus() == PaymentOrder.OrderStatus.CREATED) {
            order.setStatus(PaymentOrder.OrderStatus.FAILED);
            paymentOrderRepository.save(order);
        }

        log.info("Webhook: failure recorded | razorpayOrderId={}", razorpayOrderId);
    }

    private void recordFailedPayment(PaymentOrder order, String razorpayPaymentId,
                                     String signature, String reason) {
        Payment p = new Payment();
        p.setOrder(order);
        p.setRazorpayPaymentId(razorpayPaymentId != null
                ? razorpayPaymentId : "UNKNOWN_" + System.currentTimeMillis());
        p.setRazorpaySignature(signature);
        p.setAmount(order.getAmount());
        p.setStatus(Payment.PaymentStatus.FAILED);
        p.setFailureReason(reason);
        p.setPaymentTime(LocalDateTime.now());
        p.setWebhookVerified(false);
        paymentRepository.save(p);
    }

    /**
     * Checks if a userId belongs to a parent linked to the given studentId.
     *
     * Uses:
     *   - parentRepository.findByUserId()             → your existing repo (JOIN FETCH p.user)
     *   - parentStudentMappingRepository.existsByParentIdAndStudentId() → your existing method
     */
    private boolean isParentOfStudent(Long userId, Long studentId) {
        try {
            return parentRepository.findByUserId(userId)
                    .map(parent -> parentStudentMappingRepository
                            .existsByParentIdAndStudentId(parent.getId(), studentId))
                    .orElse(false);
        } catch (Exception e) {
            log.warn("isParentOfStudent check failed | userId={} studentId={} err={}",
                    userId, studentId, e.getMessage());
            return false;
        }
    }

    // ── Formatting ────────────────────────────────────────────────────────

    private String generateInvoiceNumber() {
        String date    = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long   counter = INVOICE_COUNTER.incrementAndGet() % 1_000_000L;
        return String.format("INV-%s-%06d", date, counter);
    }

    private String formatAmount(BigDecimal amount) {
        if (amount == null) return "₹0.00";
        return "₹" + String.format("%.2f", amount);
    }
}