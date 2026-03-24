/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Contains business logic for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.interactive_learning_portal.backend.testgeneration.dto.LatexSnippetCategoryDto;
import com.interactive_learning_portal.backend.testgeneration.dto.LatexSnippetItemDto;
import com.interactive_learning_portal.backend.testgeneration.dto.MathSymbolCategoryDto;
import com.interactive_learning_portal.backend.testgeneration.dto.MathSymbolItemDto;

@Service
public class MathSymbolCatalogService {

    // Purpose: Handles the getMathSymbols operation for this feature.
    // Inputs: None
    // Output: List<MathSymbolCategoryDto>
    public List<MathSymbolCategoryDto> getMathSymbols() {
        return List.of(
                new MathSymbolCategoryDto("Calculus", List.of(
                        new MathSymbolItemDto("Integration", "\u222B", "\u222B f(x) dx"),
                        new MathSymbolItemDto("Double Integral", "\u222C", "\u222C_D f(x,y) dA"),
                        new MathSymbolItemDto("Triple Integral", "\u222D", "\u222D_V f(x,y,z) dV"),
                        new MathSymbolItemDto("Contour Integral", "\u222E", "\u222E f(z) dz"),
                        new MathSymbolItemDto("Summation", "\u2211", "\u2211_{i=1}^{n} a_i"),
                        new MathSymbolItemDto("Product", "\u220F", "\u220F_{k=1}^{n} b_k"),
                        new MathSymbolItemDto("Limit", "lim", "lim_{x\u2192a} f(x)"),
                        new MathSymbolItemDto("Derivative", "d/dx", "d/dx (f(x))"),
                        new MathSymbolItemDto("Partial Derivative", "\u2202", "\u2202f/\u2202x"),
                        new MathSymbolItemDto("Nabla", "\u2207", "\u2207f"),
                        new MathSymbolItemDto("Infinity", "\u221E", "\u221E")
                )),
                new MathSymbolCategoryDto("Algebra", List.of(
                        new MathSymbolItemDto("Power", "^", "x^n"),
                        new MathSymbolItemDto("Square Root", "\u221A", "\u221A(x)"),
                        new MathSymbolItemDto("Nth Root", "\u207F\u221A", "\u207F\u221A(x)"),
                        new MathSymbolItemDto("Plus Minus", "\u00B1", "\u00B1"),
                        new MathSymbolItemDto("Minus Plus", "\u2213", "\u2213"),
                        new MathSymbolItemDto("Proportional To", "\u221D", "\u221D"),
                        new MathSymbolItemDto("Approximately", "\u2248", "\u2248"),
                        new MathSymbolItemDto("Not Equal", "\u2260", "\u2260")
                )),
                new MathSymbolCategoryDto("Geometry & Sets", List.of(
                        new MathSymbolItemDto("Angle", "\u2220", "\u2220ABC"),
                        new MathSymbolItemDto("Triangle", "\u25B3", "\u25B3ABC"),
                        new MathSymbolItemDto("Parallel", "\u2225", "\u2225"),
                        new MathSymbolItemDto("Perpendicular", "\u27C2", "\u27C2"),
                        new MathSymbolItemDto("Element Of", "\u2208", "x \u2208 A"),
                        new MathSymbolItemDto("Not Element Of", "\u2209", "x \u2209 A"),
                        new MathSymbolItemDto("Subset", "\u2282", "A \u2282 B"),
                        new MathSymbolItemDto("Subset Or Equal", "\u2286", "A \u2286 B"),
                        new MathSymbolItemDto("Union", "\u222A", "A \u222A B"),
                        new MathSymbolItemDto("Intersection", "\u2229", "A \u2229 B"),
                        new MathSymbolItemDto("Empty Set", "\u2205", "\u2205")
                )),
                new MathSymbolCategoryDto("Logic", List.of(
                        new MathSymbolItemDto("For All", "\u2200", "\u2200x"),
                        new MathSymbolItemDto("There Exists", "\u2203", "\u2203x"),
                        new MathSymbolItemDto("Therefore", "\u2234", "\u2234"),
                        new MathSymbolItemDto("Because", "\u2235", "\u2235"),
                        new MathSymbolItemDto("Implies", "\u21D2", "P \u21D2 Q"),
                        new MathSymbolItemDto("If And Only If", "\u21D4", "P \u21D4 Q")
                )),
                new MathSymbolCategoryDto("Greek Letters", List.of(
                        new MathSymbolItemDto("Alpha", "\u03B1", "\u03B1"),
                        new MathSymbolItemDto("Beta", "\u03B2", "\u03B2"),
                        new MathSymbolItemDto("Gamma", "\u03B3", "\u03B3"),
                        new MathSymbolItemDto("Delta", "\u0394", "\u0394"),
                        new MathSymbolItemDto("Theta", "\u03B8", "\u03B8"),
                        new MathSymbolItemDto("Lambda", "\u03BB", "\u03BB"),
                        new MathSymbolItemDto("Mu", "\u03BC", "\u03BC"),
                        new MathSymbolItemDto("Pi", "\u03C0", "\u03C0"),
                        new MathSymbolItemDto("Sigma", "\u03C3", "\u03C3"),
                        new MathSymbolItemDto("Omega", "\u03C9", "\u03C9")
                )),
                new MathSymbolCategoryDto("Vectors & Matrices", List.of(
                        new MathSymbolItemDto("Vector Arrow", "\u2192", "a\u20D7"),
                        new MathSymbolItemDto("Vector Notation", "\u20D7", "AB\u20D7"),
                        new MathSymbolItemDto("Dot Product", "\u00B7", "a \u00B7 b"),
                        new MathSymbolItemDto("Cross Product", "\u00D7", "a \u00D7 b"),
                        new MathSymbolItemDto("Magnitude", "\u2016 \u2016", "\u2016a\u2016"),
                        new MathSymbolItemDto("Determinant", "| |", "|A|"),
                        new MathSymbolItemDto("Matrix Template", "[ ]", "[a b; c d]")
                ))
        );
    }

    // Purpose: Handles the getLatexSnippets operation for this feature.
    // Inputs: None
    // Output: List<LatexSnippetCategoryDto>
    public List<LatexSnippetCategoryDto> getLatexSnippets() {
        return List.of(
                new LatexSnippetCategoryDto("Calculus", List.of(
                        new LatexSnippetItemDto("Integral", "\\int_{$1}^{$2} $3\\,d$4", "Definite integral",
                                List.of("integral", "calc", "integration")),
                        new LatexSnippetItemDto("Limit", "\\lim_{$1\\to $2} $3", "Limit expression",
                                List.of("limit", "calculus", "approach")),
                        new LatexSnippetItemDto("Derivative", "\\frac{d}{d$1}$2", "Ordinary derivative",
                                List.of("derivative", "diff", "calculus")),
                        new LatexSnippetItemDto("Partial Derivative", "\\frac{\\partial f}{\\partial x}",
                                "Partial derivative", List.of("partial", "derivative", "pd"))
                )),
                new LatexSnippetCategoryDto("Algebra", List.of(
                        new LatexSnippetItemDto("Fraction", "\\frac{$1}{$2}", "Fraction",
                                List.of("fraction", "divide", "ratio")),
                        new LatexSnippetItemDto("Power", "$1^{$2}", "Exponent",
                                List.of("power", "exponent", "superscript")),
                        new LatexSnippetItemDto("Root", "\\sqrt[$1]{$2}", "Nth root",
                                List.of("root", "sqrt", "radical")),
                        new LatexSnippetItemDto("Binomial", "\\binom{$1}{$2}", "Combinations",
                                List.of("binomial", "combination", "ncr"))
                )),
                new LatexSnippetCategoryDto("Vectors & Matrices", List.of(
                        new LatexSnippetItemDto("Vector", "\\vec{$1}", "Vector notation",
                                List.of("vector", "vec", "arrow")),
                        new LatexSnippetItemDto("Dot Product", "\\vec{$1}\\cdot\\vec{$2}", "Dot product",
                                List.of("dot product", "scalar product", "vector")),
                        new LatexSnippetItemDto("Cross Product", "\\vec{$1}\\times\\vec{$2}", "Cross product",
                                List.of("cross product", "vector product", "vector")),
                        new LatexSnippetItemDto("2x2 Matrix", "\\begin{bmatrix}$1 & $2 \\\\ $3 & $4\\end{bmatrix}",
                                "Matrix template", List.of("matrix", "2x2", "linear algebra"))
                )),
                new LatexSnippetCategoryDto("Probability & Sets", List.of(
                        new LatexSnippetItemDto("Probability", "P($1\\mid $2)", "Conditional probability",
                                List.of("probability", "conditional", "bayes")),
                        new LatexSnippetItemDto("Union", "$1\\cup $2", "Set union",
                                List.of("union", "set", "cup")),
                        new LatexSnippetItemDto("Intersection", "$1\\cap $2", "Set intersection",
                                List.of("intersection", "set", "cap")),
                        new LatexSnippetItemDto("Belongs To", "$1\\in $2", "Element of a set",
                                List.of("belongs", "element", "set"))
                )),
                new LatexSnippetCategoryDto("Greek Letters", List.of(
                        new LatexSnippetItemDto("Theta", "\\theta", "theta", List.of("theta", "greek", "angle")),
                        new LatexSnippetItemDto("Lambda", "\\lambda", "lambda", List.of("lambda", "greek", "eigen")),
                        new LatexSnippetItemDto("Pi", "\\pi", "pi", List.of("pi", "greek", "constant")),
                        new LatexSnippetItemDto("Delta", "\\Delta", "capital delta", List.of("delta", "greek", "change"))
                ))
        );
    }
}
