package com.interactive_learning_portal.backend.liveclass.dto;

public record LiveKitTokenRequest(Long classId,
                                  String roomId,
                                  String userId,
                                  String userName) {
}
