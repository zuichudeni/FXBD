// Generated from F:/project/java/FXBD/src/main/java/com/xx/Json/lexer/JSON.g4 by ANTLR 4.13.2
package com.xx.UI.complex.textArea.view.dataFormat.example.json.parser;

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
public class JSONParser extends Parser {
    public static final int
            T__0 = 1, T__1 = 2, T__2 = 3, T__3 = 4, T__4 = 5, T__5 = 6, T__6 = 7, T__7 = 8, T__8 = 9,
            STRING = 10, NUMBER = 11, WS = 12;
    public static final int
            RULE_props = 0, RULE_json = 1, RULE_object = 2, RULE_pair = 3, RULE_array = 4,
            RULE_value = 5;
    public static final String[] ruleNames = makeRuleNames();
    /**
     * @deprecated Use {@link #VOCABULARY} instead.
     */
    @Deprecated
    public static final String[] tokenNames;
    public static final String _serializedATN =
            "\u0004\u0001\fA\u0002\u0000\u0007\u0000\u0002\u0001\u0007\u0001\u0002" +
                    "\u0002\u0007\u0002\u0002\u0003\u0007\u0003\u0002\u0004\u0007\u0004\u0002" +
                    "\u0005\u0007\u0005\u0001\u0000\u0004\u0000\u000e\b\u0000\u000b\u0000\f" +
                    "\u0000\u000f\u0001\u0001\u0001\u0001\u0003\u0001\u0014\b\u0001\u0001\u0002" +
                    "\u0001\u0002\u0001\u0002\u0001\u0002\u0005\u0002\u001a\b\u0002\n\u0002" +
                    "\f\u0002\u001d\t\u0002\u0001\u0002\u0001\u0002\u0001\u0002\u0001\u0002" +
                    "\u0003\u0002#\b\u0002\u0001\u0003\u0001\u0003\u0001\u0003\u0001\u0003" +
                    "\u0001\u0004\u0001\u0004\u0001\u0004\u0001\u0004\u0005\u0004-\b\u0004" +
                    "\n\u0004\f\u00040\t\u0004\u0001\u0004\u0001\u0004\u0001\u0004\u0001\u0004" +
                    "\u0003\u00046\b\u0004\u0001\u0005\u0001\u0005\u0001\u0005\u0001\u0005" +
                    "\u0001\u0005\u0001\u0005\u0001\u0005\u0003\u0005?\b\u0005\u0001\u0005" +
                    "\u0000\u0000\u0006\u0000\u0002\u0004\u0006\b\n\u0000\u0000F\u0000\r\u0001" +
                    "\u0000\u0000\u0000\u0002\u0013\u0001\u0000\u0000\u0000\u0004\"\u0001\u0000" +
                    "\u0000\u0000\u0006$\u0001\u0000\u0000\u0000\b5\u0001\u0000\u0000\u0000" +
                    "\n>\u0001\u0000\u0000\u0000\f\u000e\u0003\u0002\u0001\u0000\r\f\u0001" +
                    "\u0000\u0000\u0000\u000e\u000f\u0001\u0000\u0000\u0000\u000f\r\u0001\u0000" +
                    "\u0000\u0000\u000f\u0010\u0001\u0000\u0000\u0000\u0010\u0001\u0001\u0000" +
                    "\u0000\u0000\u0011\u0014\u0003\u0004\u0002\u0000\u0012\u0014\u0003\b\u0004" +
                    "\u0000\u0013\u0011\u0001\u0000\u0000\u0000\u0013\u0012\u0001\u0000\u0000" +
                    "\u0000\u0014\u0003\u0001\u0000\u0000\u0000\u0015\u0016\u0005\u0001\u0000" +
                    "\u0000\u0016\u001b\u0003\u0006\u0003\u0000\u0017\u0018\u0005\u0002\u0000" +
                    "\u0000\u0018\u001a\u0003\u0006\u0003\u0000\u0019\u0017\u0001\u0000\u0000" +
                    "\u0000\u001a\u001d\u0001\u0000\u0000\u0000\u001b\u0019\u0001\u0000\u0000" +
                    "\u0000\u001b\u001c\u0001\u0000\u0000\u0000\u001c\u001e\u0001\u0000\u0000" +
                    "\u0000\u001d\u001b\u0001\u0000\u0000\u0000\u001e\u001f\u0005\u0003\u0000" +
                    "\u0000\u001f#\u0001\u0000\u0000\u0000 !\u0005\u0001\u0000\u0000!#\u0005" +
                    "\u0003\u0000\u0000\"\u0015\u0001\u0000\u0000\u0000\" \u0001\u0000\u0000" +
                    "\u0000#\u0005\u0001\u0000\u0000\u0000$%\u0005\n\u0000\u0000%&\u0005\u0004" +
                    "\u0000\u0000&\'\u0003\n\u0005\u0000\'\u0007\u0001\u0000\u0000\u0000()" +
                    "\u0005\u0005\u0000\u0000).\u0003\n\u0005\u0000*+\u0005\u0002\u0000\u0000" +
                    "+-\u0003\n\u0005\u0000,*\u0001\u0000\u0000\u0000-0\u0001\u0000\u0000\u0000" +
                    ".,\u0001\u0000\u0000\u0000./\u0001\u0000\u0000\u0000/1\u0001\u0000\u0000" +
                    "\u00000.\u0001\u0000\u0000\u000012\u0005\u0006\u0000\u000026\u0001\u0000" +
                    "\u0000\u000034\u0005\u0005\u0000\u000046\u0005\u0006\u0000\u00005(\u0001" +
                    "\u0000\u0000\u000053\u0001\u0000\u0000\u00006\t\u0001\u0000\u0000\u0000" +
                    "7?\u0005\n\u0000\u00008?\u0005\u000b\u0000\u00009?\u0003\u0004\u0002\u0000" +
                    ":?\u0003\b\u0004\u0000;?\u0005\u0007\u0000\u0000<?\u0005\b\u0000\u0000" +
                    "=?\u0005\t\u0000\u0000>7\u0001\u0000\u0000\u0000>8\u0001\u0000\u0000\u0000" +
                    ">9\u0001\u0000\u0000\u0000>:\u0001\u0000\u0000\u0000>;\u0001\u0000\u0000" +
                    "\u0000><\u0001\u0000\u0000\u0000>=\u0001\u0000\u0000\u0000?\u000b\u0001" +
                    "\u0000\u0000\u0000\u0007\u000f\u0013\u001b\".5>";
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

    public JSONParser(TokenStream input) {
        super(input);
        _interp = new ParserATNSimulator(this, _ATN, _decisionToDFA, _sharedContextCache);
    }

    private static String[] makeRuleNames() {
        return new String[]{
                "props", "json", "object", "pair", "array", "value"
        };
    }

    private static String[] makeLiteralNames() {
        return new String[]{
                null, "'{'", "','", "'}'", "':'", "'['", "']'", "'true'", "'false'",
                "'null'"
        };
    }

    private static String[] makeSymbolicNames() {
        return new String[]{
                null, null, null, null, null, null, null, null, null, null, "STRING",
                "NUMBER", "WS"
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
        return "JSON.g4";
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
                setState(13);
                _errHandler.sync(this);
                _la = _input.LA(1);
                do {
                    {
                        {
                            setState(12);
                            json();
                        }
                    }
                    setState(15);
                    _errHandler.sync(this);
                    _la = _input.LA(1);
                } while (_la == T__0 || _la == T__4);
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

    public final JsonContext json() throws RecognitionException {
        JsonContext _localctx = new JsonContext(_ctx, getState());
        enterRule(_localctx, 2, RULE_json);
        try {
            setState(19);
            _errHandler.sync(this);
            switch (_input.LA(1)) {
                case T__0:
                    enterOuterAlt(_localctx, 1);
                {
                    setState(17);
                    object();
                }
                break;
                case T__4:
                    enterOuterAlt(_localctx, 2);
                {
                    setState(18);
                    array();
                }
                break;
                default:
                    throw new NoViableAltException(this);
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

    public final ObjectContext object() throws RecognitionException {
        ObjectContext _localctx = new ObjectContext(_ctx, getState());
        enterRule(_localctx, 4, RULE_object);
        int _la;
        try {
            setState(34);
            _errHandler.sync(this);
            switch (getInterpreter().adaptivePredict(_input, 3, _ctx)) {
                case 1:
                    _localctx = new AnObjectContext(_localctx);
                    enterOuterAlt(_localctx, 1);
                {
                    setState(21);
                    match(T__0);
                    setState(22);
                    pair();
                    setState(27);
                    _errHandler.sync(this);
                    _la = _input.LA(1);
                    while (_la == T__1) {
                        {
                            {
                                setState(23);
                                match(T__1);
                                setState(24);
                                pair();
                            }
                        }
                        setState(29);
                        _errHandler.sync(this);
                        _la = _input.LA(1);
                    }
                    setState(30);
                    match(T__2);
                }
                break;
                case 2:
                    _localctx = new EmptyObjectContext(_localctx);
                    enterOuterAlt(_localctx, 2);
                {
                    setState(32);
                    match(T__0);
                    setState(33);
                    match(T__2);
                }
                break;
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

    public final PairContext pair() throws RecognitionException {
        PairContext _localctx = new PairContext(_ctx, getState());
        enterRule(_localctx, 6, RULE_pair);
        try {
            enterOuterAlt(_localctx, 1);
            {
                setState(36);
                match(STRING);
                setState(37);
                match(T__3);
                setState(38);
                value();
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

    public final ArrayContext array() throws RecognitionException {
        ArrayContext _localctx = new ArrayContext(_ctx, getState());
        enterRule(_localctx, 8, RULE_array);
        int _la;
        try {
            setState(53);
            _errHandler.sync(this);
            switch (getInterpreter().adaptivePredict(_input, 5, _ctx)) {
                case 1:
                    _localctx = new ArrayOfValuesContext(_localctx);
                    enterOuterAlt(_localctx, 1);
                {
                    setState(40);
                    match(T__4);
                    setState(41);
                    value();
                    setState(46);
                    _errHandler.sync(this);
                    _la = _input.LA(1);
                    while (_la == T__1) {
                        {
                            {
                                setState(42);
                                match(T__1);
                                setState(43);
                                value();
                            }
                        }
                        setState(48);
                        _errHandler.sync(this);
                        _la = _input.LA(1);
                    }
                    setState(49);
                    match(T__5);
                }
                break;
                case 2:
                    _localctx = new EmptyArrayContext(_localctx);
                    enterOuterAlt(_localctx, 2);
                {
                    setState(51);
                    match(T__4);
                    setState(52);
                    match(T__5);
                }
                break;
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

    public final ValueContext value() throws RecognitionException {
        ValueContext _localctx = new ValueContext(_ctx, getState());
        enterRule(_localctx, 10, RULE_value);
        try {
            setState(62);
            _errHandler.sync(this);
            switch (_input.LA(1)) {
                case STRING:
                    _localctx = new StringContext(_localctx);
                    enterOuterAlt(_localctx, 1);
                {
                    setState(55);
                    match(STRING);
                }
                break;
                case NUMBER:
                    _localctx = new AtomContext(_localctx);
                    enterOuterAlt(_localctx, 2);
                {
                    setState(56);
                    match(NUMBER);
                }
                break;
                case T__0:
                    _localctx = new ObjectValueContext(_localctx);
                    enterOuterAlt(_localctx, 3);
                {
                    setState(57);
                    object();
                }
                break;
                case T__4:
                    _localctx = new ArrayValueContext(_localctx);
                    enterOuterAlt(_localctx, 4);
                {
                    setState(58);
                    array();
                }
                break;
                case T__6:
                    _localctx = new AtomContext(_localctx);
                    enterOuterAlt(_localctx, 5);
                {
                    setState(59);
                    match(T__6);
                }
                break;
                case T__7:
                    _localctx = new AtomContext(_localctx);
                    enterOuterAlt(_localctx, 6);
                {
                    setState(60);
                    match(T__7);
                }
                break;
                case T__8:
                    _localctx = new AtomContext(_localctx);
                    enterOuterAlt(_localctx, 7);
                {
                    setState(61);
                    match(T__8);
                }
                break;
                default:
                    throw new NoViableAltException(this);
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

        public List<JsonContext> json() {
            return getRuleContexts(JsonContext.class);
        }

        public JsonContext json(int i) {
            return getRuleContext(JsonContext.class, i);
        }

        @Override
        public int getRuleIndex() {
            return RULE_props;
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof JSONListener) ((JSONListener) listener).enterProps(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof JSONListener) ((JSONListener) listener).exitProps(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof JSONVisitor) return ((JSONVisitor<? extends T>) visitor).visitProps(this);
            else return visitor.visitChildren(this);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class JsonContext extends ParserRuleContext {
        public JsonContext(ParserRuleContext parent, int invokingState) {
            super(parent, invokingState);
        }

        public ObjectContext object() {
            return getRuleContext(ObjectContext.class, 0);
        }

        public ArrayContext array() {
            return getRuleContext(ArrayContext.class, 0);
        }

        @Override
        public int getRuleIndex() {
            return RULE_json;
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof JSONListener) ((JSONListener) listener).enterJson(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof JSONListener) ((JSONListener) listener).exitJson(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof JSONVisitor) return ((JSONVisitor<? extends T>) visitor).visitJson(this);
            else return visitor.visitChildren(this);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class ObjectContext extends ParserRuleContext {
        public ObjectContext(ParserRuleContext parent, int invokingState) {
            super(parent, invokingState);
        }

        public ObjectContext() {
        }

        @Override
        public int getRuleIndex() {
            return RULE_object;
        }

        public void copyFrom(ObjectContext ctx) {
            super.copyFrom(ctx);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class AnObjectContext extends ObjectContext {
        public AnObjectContext(ObjectContext ctx) {
            copyFrom(ctx);
        }

        public List<PairContext> pair() {
            return getRuleContexts(PairContext.class);
        }

        public PairContext pair(int i) {
            return getRuleContext(PairContext.class, i);
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof JSONListener) ((JSONListener) listener).enterAnObject(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof JSONListener) ((JSONListener) listener).exitAnObject(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof JSONVisitor) return ((JSONVisitor<? extends T>) visitor).visitAnObject(this);
            else return visitor.visitChildren(this);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class EmptyObjectContext extends ObjectContext {
        public EmptyObjectContext(ObjectContext ctx) {
            copyFrom(ctx);
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof JSONListener) ((JSONListener) listener).enterEmptyObject(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof JSONListener) ((JSONListener) listener).exitEmptyObject(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof JSONVisitor) return ((JSONVisitor<? extends T>) visitor).visitEmptyObject(this);
            else return visitor.visitChildren(this);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class PairContext extends ParserRuleContext {
        public PairContext(ParserRuleContext parent, int invokingState) {
            super(parent, invokingState);
        }

        public TerminalNode STRING() {
            return getToken(JSONParser.STRING, 0);
        }

        public ValueContext value() {
            return getRuleContext(ValueContext.class, 0);
        }

        @Override
        public int getRuleIndex() {
            return RULE_pair;
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof JSONListener) ((JSONListener) listener).enterPair(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof JSONListener) ((JSONListener) listener).exitPair(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof JSONVisitor) return ((JSONVisitor<? extends T>) visitor).visitPair(this);
            else return visitor.visitChildren(this);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class ArrayContext extends ParserRuleContext {
        public ArrayContext(ParserRuleContext parent, int invokingState) {
            super(parent, invokingState);
        }

        public ArrayContext() {
        }

        @Override
        public int getRuleIndex() {
            return RULE_array;
        }

        public void copyFrom(ArrayContext ctx) {
            super.copyFrom(ctx);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class ArrayOfValuesContext extends ArrayContext {
        public ArrayOfValuesContext(ArrayContext ctx) {
            copyFrom(ctx);
        }

        public List<ValueContext> value() {
            return getRuleContexts(ValueContext.class);
        }

        public ValueContext value(int i) {
            return getRuleContext(ValueContext.class, i);
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof JSONListener) ((JSONListener) listener).enterArrayOfValues(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof JSONListener) ((JSONListener) listener).exitArrayOfValues(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof JSONVisitor) return ((JSONVisitor<? extends T>) visitor).visitArrayOfValues(this);
            else return visitor.visitChildren(this);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class EmptyArrayContext extends ArrayContext {
        public EmptyArrayContext(ArrayContext ctx) {
            copyFrom(ctx);
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof JSONListener) ((JSONListener) listener).enterEmptyArray(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof JSONListener) ((JSONListener) listener).exitEmptyArray(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof JSONVisitor) return ((JSONVisitor<? extends T>) visitor).visitEmptyArray(this);
            else return visitor.visitChildren(this);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class ValueContext extends ParserRuleContext {
        public ValueContext(ParserRuleContext parent, int invokingState) {
            super(parent, invokingState);
        }

        public ValueContext() {
        }

        @Override
        public int getRuleIndex() {
            return RULE_value;
        }

        public void copyFrom(ValueContext ctx) {
            super.copyFrom(ctx);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class ObjectValueContext extends ValueContext {
        public ObjectValueContext(ValueContext ctx) {
            copyFrom(ctx);
        }

        public ObjectContext object() {
            return getRuleContext(ObjectContext.class, 0);
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof JSONListener) ((JSONListener) listener).enterObjectValue(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof JSONListener) ((JSONListener) listener).exitObjectValue(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof JSONVisitor) return ((JSONVisitor<? extends T>) visitor).visitObjectValue(this);
            else return visitor.visitChildren(this);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class StringContext extends ValueContext {
        public StringContext(ValueContext ctx) {
            copyFrom(ctx);
        }

        public TerminalNode STRING() {
            return getToken(JSONParser.STRING, 0);
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof JSONListener) ((JSONListener) listener).enterString(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof JSONListener) ((JSONListener) listener).exitString(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof JSONVisitor) return ((JSONVisitor<? extends T>) visitor).visitString(this);
            else return visitor.visitChildren(this);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class ArrayValueContext extends ValueContext {
        public ArrayValueContext(ValueContext ctx) {
            copyFrom(ctx);
        }

        public ArrayContext array() {
            return getRuleContext(ArrayContext.class, 0);
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof JSONListener) ((JSONListener) listener).enterArrayValue(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof JSONListener) ((JSONListener) listener).exitArrayValue(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof JSONVisitor) return ((JSONVisitor<? extends T>) visitor).visitArrayValue(this);
            else return visitor.visitChildren(this);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class AtomContext extends ValueContext {
        public AtomContext(ValueContext ctx) {
            copyFrom(ctx);
        }

        public TerminalNode NUMBER() {
            return getToken(JSONParser.NUMBER, 0);
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof JSONListener) ((JSONListener) listener).enterAtom(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof JSONListener) ((JSONListener) listener).exitAtom(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof JSONVisitor) return ((JSONVisitor<? extends T>) visitor).visitAtom(this);
            else return visitor.visitChildren(this);
        }
    }
}