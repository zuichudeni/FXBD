// Generated from F:/project/java/FXBD/src/main/java/com/xx/property/lexer/PropertyFile.g4 by ANTLR 4.13.2
package com.xx.antlr.property.parser;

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
public class PropertyFileParser extends Parser {
    public static final int
            T__0 = 1, T__1 = 2, T__2 = 3, ID = 4, STRING = 5, WS = 6;
    public static final int
            RULE_file = 0, RULE_prop = 1;
    public static final String[] ruleNames = makeRuleNames();
    /**
     * @deprecated Use {@link #VOCABULARY} instead.
     */
    @Deprecated
    public static final String[] tokenNames;
    public static final String _serializedATN =
            "\u0004\u0001\u0006\u0013\u0002\u0000\u0007\u0000\u0002\u0001\u0007\u0001" +
                    "\u0001\u0000\u0004\u0000\u0006\b\u0000\u000b\u0000\f\u0000\u0007\u0001" +
                    "\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0003\u0001\u000e\b\u0001\u0001" +
                    "\u0001\u0003\u0001\u0011\b\u0001\u0001\u0001\u0000\u0000\u0002\u0000\u0002" +
                    "\u0000\u0000\u0013\u0000\u0005\u0001\u0000\u0000\u0000\u0002\t\u0001\u0000" +
                    "\u0000\u0000\u0004\u0006\u0003\u0002\u0001\u0000\u0005\u0004\u0001\u0000" +
                    "\u0000\u0000\u0006\u0007\u0001\u0000\u0000\u0000\u0007\u0005\u0001\u0000" +
                    "\u0000\u0000\u0007\b\u0001\u0000\u0000\u0000\b\u0001\u0001\u0000\u0000" +
                    "\u0000\t\n\u0005\u0004\u0000\u0000\n\u000b\u0005\u0001\u0000\u0000\u000b" +
                    "\u0010\u0005\u0005\u0000\u0000\f\u000e\u0005\u0002\u0000\u0000\r\f\u0001" +
                    "\u0000\u0000\u0000\r\u000e\u0001\u0000\u0000\u0000\u000e\u000f\u0001\u0000" +
                    "\u0000\u0000\u000f\u0011\u0005\u0003\u0000\u0000\u0010\r\u0001\u0000\u0000" +
                    "\u0000\u0010\u0011\u0001\u0000\u0000\u0000\u0011\u0003\u0001\u0000\u0000" +
                    "\u0000\u0003\u0007\r\u0010";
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

    public PropertyFileParser(TokenStream input) {
        super(input);
        _interp = new ParserATNSimulator(this, _ATN, _decisionToDFA, _sharedContextCache);
    }

    private static String[] makeRuleNames() {
        return new String[]{
                "file", "prop"
        };
    }

    private static String[] makeLiteralNames() {
        return new String[]{
                null, "'='", "'\\r'", "'\\n'"
        };
    }

    private static String[] makeSymbolicNames() {
        return new String[]{
                null, null, null, null, "ID", "STRING", "WS"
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
        return "PropertyFile.g4";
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
                setState(5);
                _errHandler.sync(this);
                _la = _input.LA(1);
                do {
                    {
                        {
                            setState(4);
                            prop();
                        }
                    }
                    setState(7);
                    _errHandler.sync(this);
                    _la = _input.LA(1);
                } while (_la == ID);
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

    public final PropContext prop() throws RecognitionException {
        PropContext _localctx = new PropContext(_ctx, getState());
        enterRule(_localctx, 2, RULE_prop);
        int _la;
        try {
            enterOuterAlt(_localctx, 1);
            {
                setState(9);
                match(ID);
                setState(10);
                match(T__0);
                setState(11);
                match(STRING);
                setState(16);
                _errHandler.sync(this);
                _la = _input.LA(1);
                if (_la == T__1 || _la == T__2) {
                    {
                        setState(13);
                        _errHandler.sync(this);
                        _la = _input.LA(1);
                        if (_la == T__1) {
                            {
                                setState(12);
                                match(T__1);
                            }
                        }

                        setState(15);
                        match(T__2);
                    }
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

    @SuppressWarnings("CheckReturnValue")
    public static class FileContext extends ParserRuleContext {
        public FileContext(ParserRuleContext parent, int invokingState) {
            super(parent, invokingState);
        }

        public List<PropContext> prop() {
            return getRuleContexts(PropContext.class);
        }

        public PropContext prop(int i) {
            return getRuleContext(PropContext.class, i);
        }

        @Override
        public int getRuleIndex() {
            return RULE_file;
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof PropertyFileListener) ((PropertyFileListener) listener).enterFile(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof PropertyFileListener) ((PropertyFileListener) listener).exitFile(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof PropertyFileVisitor)
                return ((PropertyFileVisitor<? extends T>) visitor).visitFile(this);
            else return visitor.visitChildren(this);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class PropContext extends ParserRuleContext {
        public PropContext(ParserRuleContext parent, int invokingState) {
            super(parent, invokingState);
        }

        public TerminalNode ID() {
            return getToken(PropertyFileParser.ID, 0);
        }

        public TerminalNode STRING() {
            return getToken(PropertyFileParser.STRING, 0);
        }

        @Override
        public int getRuleIndex() {
            return RULE_prop;
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof PropertyFileListener) ((PropertyFileListener) listener).enterProp(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof PropertyFileListener) ((PropertyFileListener) listener).exitProp(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof PropertyFileVisitor)
                return ((PropertyFileVisitor<? extends T>) visitor).visitProp(this);
            else return visitor.visitChildren(this);
        }
    }
}