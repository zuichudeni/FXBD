// Generated from F:/project/java/FXBD/src/main/java/com/xx/Rows/lexer/Rows.g4 by ANTLR 4.13.2
package com.xx.antlr.Rows.parser;

import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.atn.ATN;
import org.antlr.v4.runtime.atn.ATNDeserializer;
import org.antlr.v4.runtime.atn.ParserATNSimulator;
import org.antlr.v4.runtime.atn.PredictionContextCache;
import org.antlr.v4.runtime.dfa.DFA;
import org.antlr.v4.runtime.tree.ParseTreeListener;
import org.antlr.v4.runtime.tree.ParseTreeVisitor;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.List;

@SuppressWarnings({"all", "warnings", "unchecked", "unused", "cast", "CheckReturnValue", "this-escape"})
public class RowsParser extends Parser {
    public static final int
            TAB = 1, NL = 2, STUFF = 3;
    public static final int
            RULE_props = 0, RULE_file = 1, RULE_row = 2;
    public static final String[] ruleNames = makeRuleNames();
    /**
     * @deprecated Use {@link #VOCABULARY} instead.
     */
    @Deprecated
    public static final String[] tokenNames;
    public static final String _serializedATN =
            "\u0004\u0001\u0003\u0019\u0002\u0000\u0007\u0000\u0002\u0001\u0007\u0001" +
                    "\u0002\u0002\u0007\u0002\u0001\u0000\u0004\u0000\b\b\u0000\u000b\u0000" +
                    "\f\u0000\t\u0001\u0001\u0001\u0001\u0001\u0001\u0004\u0001\u000f\b\u0001" +
                    "\u000b\u0001\f\u0001\u0010\u0001\u0002\u0001\u0002\u0004\u0002\u0015\b" +
                    "\u0002\u000b\u0002\f\u0002\u0016\u0001\u0002\u0000\u0000\u0003\u0000\u0002" +
                    "\u0004\u0000\u0000\u0018\u0000\u0007\u0001\u0000\u0000\u0000\u0002\u000e" +
                    "\u0001\u0000\u0000\u0000\u0004\u0014\u0001\u0000\u0000\u0000\u0006\b\u0003" +
                    "\u0002\u0001\u0000\u0007\u0006\u0001\u0000\u0000\u0000\b\t\u0001\u0000" +
                    "\u0000\u0000\t\u0007\u0001\u0000\u0000\u0000\t\n\u0001\u0000\u0000\u0000" +
                    "\n\u0001\u0001\u0000\u0000\u0000\u000b\f\u0003\u0004\u0002\u0000\f\r\u0005" +
                    "\u0002\u0000\u0000\r\u000f\u0001\u0000\u0000\u0000\u000e\u000b\u0001\u0000" +
                    "\u0000\u0000\u000f\u0010\u0001\u0000\u0000\u0000\u0010\u000e\u0001\u0000" +
                    "\u0000\u0000\u0010\u0011\u0001\u0000\u0000\u0000\u0011\u0003\u0001\u0000" +
                    "\u0000\u0000\u0012\u0013\u0005\u0003\u0000\u0000\u0013\u0015\u0006\u0002" +
                    "\uffff\uffff\u0000\u0014\u0012\u0001\u0000\u0000\u0000\u0015\u0016\u0001" +
                    "\u0000\u0000\u0000\u0016\u0014\u0001\u0000\u0000\u0000\u0016\u0017\u0001" +
                    "\u0000\u0000\u0000\u0017\u0005\u0001\u0000\u0000\u0000\u0003\t\u0010\u0016";
    public static final ATN _ATN =
            new ATNDeserializer().deserialize(_serializedATN.toCharArray());
    protected static final DFA[] _decisionToDFA;
    protected static final PredictionContextCache _sharedContextCache =
            new PredictionContextCache();
    private static final String[] _LITERAL_NAMES = makeLiteralNames();
    private static final String[] _SYMBOLIC_NAMES = makeSymbolicNames();
    public static final Vocabulary VOCABULARY = new VocabularyImpl(_LITERAL_NAMES, _SYMBOLIC_NAMES);

    static {
        RuntimeMetaData.checkVersion("4.13.2", RuntimeMetaData.VERSION);
    }

    static {
        tokenNames = new String[_SYMBOLIC_NAMES.length];
        for (int i = 0; i < tokenNames.length; i++) {
            tokenNames[i] = VOCABULARY.getLiteralName(i);
            if (tokenNames[i] == null) {
                tokenNames[i] = VOCABULARY.getSymbolicName(i);
            }

            if (tokenNames[i] == null) {
                tokenNames[i] = "<INVALID>";
            }
        }
    }

    static {
        _decisionToDFA = new DFA[_ATN.getNumberOfDecisions()];
        for (int i = 0; i < _ATN.getNumberOfDecisions(); i++) {
            _decisionToDFA[i] = new DFA(_ATN.getDecisionState(i), i);
        }
    }

    // 在生成的RowsParser中添加一些成员
    int col;

    public RowsParser(TokenStream input, int col) {
        //    自定义构造器
        this(input);
        this.col = col;
    }

    public RowsParser(TokenStream input) {
        super(input);
        _interp = new ParserATNSimulator(this, _ATN, _decisionToDFA, _sharedContextCache);
    }

    private static String[] makeRuleNames() {
        return new String[]{
                "props", "file", "row"
        };
    }

    private static String[] makeLiteralNames() {
        return new String[]{
                null, "'\\t'"
        };
    }

    private static String[] makeSymbolicNames() {
        return new String[]{
                null, "TAB", "NL", "STUFF"
        };
    }

    @Override
    @Deprecated
    public String[] getTokenNames() {
        return tokenNames;
    }

    @Override

    public Vocabulary getVocabulary() {
        return VOCABULARY;
    }

    @Override
    public String getGrammarFileName() {
        return "Rows.g4";
    }

    @Override
    public String[] getRuleNames() {
        return ruleNames;
    }

    @Override
    public String getSerializedATN() {
        return _serializedATN;
    }

    @Override
    public ATN getATN() {
        return _ATN;
    }

    public final PropsContext props() throws RecognitionException {
        PropsContext _localctx = new PropsContext(_ctx, getState());
        enterRule(_localctx, 0, RULE_props);
        int _la;
        try {
            enterOuterAlt(_localctx, 1);
            {
                setState(7);
                _errHandler.sync(this);
                _la = _input.LA(1);
                do {
                    {
                        {
                            setState(6);
                            file();
                        }
                    }
                    setState(9);
                    _errHandler.sync(this);
                    _la = _input.LA(1);
                } while (_la == STUFF);
            }
        } catch (RecognitionException re) {
            _localctx.exception = re;
            _errHandler.reportError(this, re);
            _errHandler.recover(this, re);
        } finally {
            exitRule();
        }
        return _localctx;
    }

    public final FileContext file() throws RecognitionException {
        FileContext _localctx = new FileContext(_ctx, getState());
        enterRule(_localctx, 2, RULE_file);
        try {
            int _alt;
            enterOuterAlt(_localctx, 1);
            {
                setState(14);
                _errHandler.sync(this);
                _alt = 1;
                do {
                    switch (_alt) {
                        case 1: {
                            {
                                setState(11);
                                row();
                                setState(12);
                                match(NL);
                            }
                        }
                        break;
                        default:
                            throw new NoViableAltException(this);
                    }
                    setState(16);
                    _errHandler.sync(this);
                    _alt = getInterpreter().adaptivePredict(_input, 1, _ctx);
                } while (_alt != 2 && _alt != org.antlr.v4.runtime.atn.ATN.INVALID_ALT_NUMBER);
            }
        } catch (RecognitionException re) {
            _localctx.exception = re;
            _errHandler.reportError(this, re);
            _errHandler.recover(this, re);
        } finally {
            exitRule();
        }
        return _localctx;
    }

    public final RowContext row() throws RecognitionException {
        RowContext _localctx = new RowContext(_ctx, getState());
        enterRule(_localctx, 4, RULE_row);
        int _la;
        try {
            enterOuterAlt(_localctx, 1);
            {
                setState(20);
                _errHandler.sync(this);
                _la = _input.LA(1);
                do {
                    {
                        {
                            setState(18);
                            ((RowContext) _localctx).STUFF = match(STUFF);

                            _localctx.i++;
                            if (_localctx.i == col)
                                System.out.println((((RowContext) _localctx).STUFF != null ? ((RowContext) _localctx).STUFF.getText() : null));

                        }
                    }
                    setState(22);
                    _errHandler.sync(this);
                    _la = _input.LA(1);
                } while (_la == STUFF);
            }
        } catch (RecognitionException re) {
            _localctx.exception = re;
            _errHandler.reportError(this, re);
            _errHandler.recover(this, re);
        } finally {
            exitRule();
        }
        return _localctx;
    }

    @SuppressWarnings("CheckReturnValue")
    public static class PropsContext extends ParserRuleContext {
        public PropsContext(ParserRuleContext parent, int invokingState) {
            super(parent, invokingState);
        }

        public List<FileContext> file() {
            return getRuleContexts(FileContext.class);
        }

        public FileContext file(int i) {
            return getRuleContext(FileContext.class, i);
        }

        @Override
        public int getRuleIndex() {
            return RULE_props;
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof RowsListener) ((RowsListener) listener).enterProps(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof RowsListener) ((RowsListener) listener).exitProps(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof RowsVisitor) return ((RowsVisitor<? extends T>) visitor).visitProps(this);
            else return visitor.visitChildren(this);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class FileContext extends ParserRuleContext {
        public FileContext(ParserRuleContext parent, int invokingState) {
            super(parent, invokingState);
        }

        public List<RowContext> row() {
            return getRuleContexts(RowContext.class);
        }

        public RowContext row(int i) {
            return getRuleContext(RowContext.class, i);
        }

        public List<TerminalNode> NL() {
            return getTokens(RowsParser.NL);
        }

        public TerminalNode NL(int i) {
            return getToken(RowsParser.NL, i);
        }

        @Override
        public int getRuleIndex() {
            return RULE_file;
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof RowsListener) ((RowsListener) listener).enterFile(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof RowsListener) ((RowsListener) listener).exitFile(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof RowsVisitor) return ((RowsVisitor<? extends T>) visitor).visitFile(this);
            else return visitor.visitChildren(this);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class RowContext extends ParserRuleContext {
        public int i = 0;
        public Token STUFF;

        public RowContext(ParserRuleContext parent, int invokingState) {
            super(parent, invokingState);
        }

        public List<TerminalNode> STUFF() {
            return getTokens(RowsParser.STUFF);
        }

        public TerminalNode STUFF(int i) {
            return getToken(RowsParser.STUFF, i);
        }

        @Override
        public int getRuleIndex() {
            return RULE_row;
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof RowsListener) ((RowsListener) listener).enterRow(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof RowsListener) ((RowsListener) listener).exitRow(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof RowsVisitor) return ((RowsVisitor<? extends T>) visitor).visitRow(this);
            else return visitor.visitChildren(this);
        }
    }
}