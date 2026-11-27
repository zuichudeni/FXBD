// Generated from F:/project/java/FXBD/src/main/java/com/xx/starter/array/ArrayInit.g4 by ANTLR 4.13.2
package com.xx.antlr.arrayInit.parser;

import org.antlr.v4.runtime.tree.ParseTreeVisitor;

/**
 * This interface defines a complete generic visitor for a parse tree produced
 * by {@link ArrayInitParser}.
 *
 * @param <T> The return type of the visit operation. Use {@link Void} for
 *            operations with no return type.
 */
public interface ArrayInitVisitor<T> extends ParseTreeVisitor<T> {
    /**
     * Visit a parse tree produced by {@link ArrayInitParser#prog}.
     *
     * @param ctx the parse tree
     * @return the visitor result
     */
    T visitProg(ArrayInitParser.ProgContext ctx);

    /**
     * Visit a parse tree produced by {@link ArrayInitParser#init}.
     *
     * @param ctx the parse tree
     * @return the visitor result
     */
    T visitInit(ArrayInitParser.InitContext ctx);

    /**
     * Visit a parse tree produced by {@link ArrayInitParser#value}.
     *
     * @param ctx the parse tree
     * @return the visitor result
     */
    T visitValue(ArrayInitParser.ValueContext ctx);
}