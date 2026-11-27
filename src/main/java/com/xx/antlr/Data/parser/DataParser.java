// Generated from F:/project/java/FXBD/src/main/java/com/xx/Data/lexer/Data.g4 by ANTLR 4.13.2
package com.xx.antlr.Data.parser;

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
public class DataParser extends Parser {
    public static final int
            INT = 1, WS = 2;
    public static final int
            RULE_file = 0, RULE_group = 1, RULE_sequence = 2;
    public static final String[] ruleNames = makeRuleNames();
    /**
     * @deprecated Use {@link #VOCABULARY} instead.
     */
    @Deprecated
    public static final String[] tokenNames;
    public static final String _serializedATN =
            "\u0004\u0001\u0002\u0017\u0002\u0000\u0007\u0000\u0002\u0001\u0007\u0001" +
                    "\u0002\u0002\u0007\u0002\u0001\u0000\u0004\u0000\b\b\u0000\u000b\u0000" +
                    "\f\u0000\t\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0002\u0001\u0002" +
                    "\u0001\u0002\u0005\u0002\u0012\b\u0002\n\u0002\f\u0002\u0015\t\u0002\u0001" +
                    "\u0002\u0000\u0000\u0003\u0000\u0002\u0004\u0000\u0000\u0015\u0000\u0007" +
                    "\u0001\u0000\u0000\u0000\u0002\u000b\u0001\u0000\u0000\u0000\u0004\u0013" +
                    "\u0001\u0000\u0000\u0000\u0006\b\u0003\u0002\u0001\u0000\u0007\u0006\u0001" +
                    "\u0000\u0000\u0000\b\t\u0001\u0000\u0000\u0000\t\u0007\u0001\u0000\u0000" +
                    "\u0000\t\n\u0001\u0000\u0000\u0000\n\u0001\u0001\u0000\u0000\u0000\u000b" +
                    "\f\u0005\u0001\u0000\u0000\f\r\u0003\u0004\u0002\u0000\r\u0003\u0001\u0000" +
                    "\u0000\u0000\u000e\u000f\u0004\u0002\u0000\u0001\u000f\u0010\u0005\u0001" +
                    "\u0000\u0000\u0010\u0012\u0006\u0002\uffff\uffff\u0000\u0011\u000e\u0001" +
                    "\u0000\u0000\u0000\u0012\u0015\u0001\u0000\u0000\u0000\u0013\u0011\u0001" +
                    "\u0000\u0000\u0000\u0013\u0014\u0001\u0000\u0000\u0000\u0014\u0005\u0001" +
                    "\u0000\u0000\u0000\u0015\u0013\u0001\u0000\u0000\u0000\u0002\t\u0013";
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

    public DataParser(TokenStream input) {
        super(input);
        _interp = new ParserATNSimulator(this, _ATN, _decisionToDFA, _sharedContextCache);
    }

    private static String[] makeRuleNames() {
        return new String[]{
                "file", "group", "sequence"
        };
    }

    private static String[] makeLiteralNames() {
        return new String[]{
        };
    }

    private static String[] makeSymbolicNames() {
        return new String[]{
                null, "INT", "WS"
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
        return "Data.g4";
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

    public final FileContext file() throws RecognitionException {
        FileContext _localctx = new FileContext(_ctx, getState());
        enterRule(_localctx, 0, RULE_file);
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
                            group();
                        }
                    }
                    setState(9);
                    _errHandler.sync(this);
                    _la = _input.LA(1);
                } while (_la == INT);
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

    public final GroupContext group() throws RecognitionException {
        GroupContext _localctx = new GroupContext(_ctx, getState());
        enterRule(_localctx, 2, RULE_group);
        try {
            enterOuterAlt(_localctx, 1);
            {
                setState(11);
                ((GroupContext) _localctx).INT = match(INT);
                setState(12);
                sequence((((GroupContext) _localctx).INT != null ? Integer.valueOf(((GroupContext) _localctx).INT.getText()) : 0));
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

    public final SequenceContext sequence(int n) throws RecognitionException {
        SequenceContext _localctx = new SequenceContext(_ctx, getState(), n);
        enterRule(_localctx, 4, RULE_sequence);
        try {
            int _alt;
            enterOuterAlt(_localctx, 1);
            {
                setState(19);
                _errHandler.sync(this);
                _alt = getInterpreter().adaptivePredict(_input, 1, _ctx);
                while (_alt != 2 && _alt != org.antlr.v4.runtime.atn.ATN.INVALID_ALT_NUMBER) {
                    if (_alt == 1) {
                        {
                            {
                                setState(14);
                                if (!(_localctx.i <= _localctx.n)) throw new FailedPredicateException(this, "$i <= $n");
                                setState(15);
                                match(INT);
                                _localctx.i++;
                            }
                        }
                    }
                    setState(21);
                    _errHandler.sync(this);
                    _alt = getInterpreter().adaptivePredict(_input, 1, _ctx);
                }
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

    public boolean sempred(RuleContext _localctx, int ruleIndex, int predIndex) {
        switch (ruleIndex) {
            case 2:
                return sequence_sempred((SequenceContext) _localctx, predIndex);
        }
        return true;
    }

    private boolean sequence_sempred(SequenceContext _localctx, int predIndex) {
        switch (predIndex) {
            case 0:
                return _localctx.i <= _localctx.n;
        }
        return true;
    }

    @SuppressWarnings("CheckReturnValue")
    public static class FileContext extends ParserRuleContext {
        public FileContext(ParserRuleContext parent, int invokingState) {
            super(parent, invokingState);
        }

        public List<GroupContext> group() {
            return getRuleContexts(GroupContext.class);
        }

        public GroupContext group(int i) {
            return getRuleContext(GroupContext.class, i);
        }

        @Override
        public int getRuleIndex() {
            return RULE_file;
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof DataListener) ((DataListener) listener).enterFile(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof DataListener) ((DataListener) listener).exitFile(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof DataVisitor) return ((DataVisitor<? extends T>) visitor).visitFile(this);
            else return visitor.visitChildren(this);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class GroupContext extends ParserRuleContext {
        public Token INT;

        public GroupContext(ParserRuleContext parent, int invokingState) {
            super(parent, invokingState);
        }

        public TerminalNode INT() {
            return getToken(DataParser.INT, 0);
        }

        public SequenceContext sequence() {
            return getRuleContext(SequenceContext.class, 0);
        }

        @Override
        public int getRuleIndex() {
            return RULE_group;
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof DataListener) ((DataListener) listener).enterGroup(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof DataListener) ((DataListener) listener).exitGroup(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof DataVisitor) return ((DataVisitor<? extends T>) visitor).visitGroup(this);
            else return visitor.visitChildren(this);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class SequenceContext extends ParserRuleContext {
        public int n;
        public int i = 1;
        ;

        public SequenceContext(ParserRuleContext parent, int invokingState) {
            super(parent, invokingState);
        }

        public SequenceContext(ParserRuleContext parent, int invokingState, int n) {
            super(parent, invokingState);
            this.n = n;
        }

        public List<TerminalNode> INT() {
            return getTokens(DataParser.INT);
        }

        public TerminalNode INT(int i) {
            return getToken(DataParser.INT, i);
        }

        @Override
        public int getRuleIndex() {
            return RULE_sequence;
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof DataListener) ((DataListener) listener).enterSequence(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof DataListener) ((DataListener) listener).exitSequence(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof DataVisitor) return ((DataVisitor<? extends T>) visitor).visitSequence(this);
            else return visitor.visitChildren(this);
        }
    }
}