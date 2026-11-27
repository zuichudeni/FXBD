// Generated from F:/project/java/FXBD/src/main/java/com/xx/dot/DOT.g4 by ANTLR 4.13.2
package com.xx.antlr.dot;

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
public class DOTParser extends Parser {
    public static final int
            T__0 = 1, T__1 = 2, T__2 = 3, T__3 = 4, T__4 = 5, T__5 = 6, T__6 = 7, T__7 = 8, T__8 = 9,
            T__9 = 10, STRICT = 11, GRAPH = 12, DIGRAPH = 13, NODE = 14, EDGE = 15, SUBGRAPH = 16,
            ID = 17, NUMBER = 18, STRING = 19, HTML_STRING = 20, PREPROC = 21, NW = 22;
    public static final int
            RULE_props = 0, RULE_graph = 1, RULE_stmt_list = 2, RULE_stmt = 3, RULE_attr_stmt = 4,
            RULE_attr_list = 5, RULE_a_list = 6, RULE_edge_stmt = 7, RULE_edgeRHS = 8,
            RULE_edgeop = 9, RULE_node_stmt = 10, RULE_node_id = 11, RULE_port = 12,
            RULE_subgraph = 13, RULE_id = 14;
    public static final String[] ruleNames = makeRuleNames();
    /**
     * @deprecated Use {@link #VOCABULARY} instead.
     */
    @Deprecated
    public static final String[] tokenNames;
    public static final String _serializedATN =
            "\u0004\u0001\u0016\u0087\u0002\u0000\u0007\u0000\u0002\u0001\u0007\u0001" +
                    "\u0002\u0002\u0007\u0002\u0002\u0003\u0007\u0003\u0002\u0004\u0007\u0004" +
                    "\u0002\u0005\u0007\u0005\u0002\u0006\u0007\u0006\u0002\u0007\u0007\u0007" +
                    "\u0002\b\u0007\b\u0002\t\u0007\t\u0002\n\u0007\n\u0002\u000b\u0007\u000b" +
                    "\u0002\f\u0007\f\u0002\r\u0007\r\u0002\u000e\u0007\u000e\u0001\u0000\u0004" +
                    "\u0000 \b\u0000\u000b\u0000\f\u0000!\u0001\u0001\u0003\u0001%\b\u0001" +
                    "\u0001\u0001\u0001\u0001\u0003\u0001)\b\u0001\u0001\u0001\u0001\u0001" +
                    "\u0001\u0001\u0001\u0001\u0001\u0002\u0001\u0002\u0003\u00021\b\u0002" +
                    "\u0005\u00023\b\u0002\n\u0002\f\u00026\t\u0002\u0001\u0003\u0001\u0003" +
                    "\u0001\u0003\u0001\u0003\u0001\u0003\u0001\u0003\u0001\u0003\u0001\u0003" +
                    "\u0003\u0003@\b\u0003\u0001\u0004\u0001\u0004\u0001\u0004\u0003\u0004" +
                    "E\b\u0004\u0001\u0004\u0001\u0004\u0001\u0005\u0001\u0005\u0003\u0005" +
                    "K\b\u0005\u0001\u0005\u0001\u0005\u0001\u0006\u0001\u0006\u0001\u0006" +
                    "\u0003\u0006R\b\u0006\u0001\u0006\u0003\u0006U\b\u0006\u0004\u0006W\b" +
                    "\u0006\u000b\u0006\f\u0006X\u0001\u0007\u0001\u0007\u0003\u0007]\b\u0007" +
                    "\u0001\u0007\u0001\u0007\u0003\u0007a\b\u0007\u0001\b\u0001\b\u0001\b" +
                    "\u0003\bf\b\b\u0004\bh\b\b\u000b\b\f\bi\u0001\t\u0001\t\u0001\n\u0001" +
                    "\n\u0001\n\u0001\u000b\u0001\u000b\u0003\u000bs\b\u000b\u0001\f\u0001" +
                    "\f\u0001\f\u0001\f\u0003\fy\b\f\u0001\r\u0001\r\u0003\r}\b\r\u0003\r\u007f" +
                    "\b\r\u0001\r\u0001\r\u0001\r\u0001\r\u0001\u000e\u0001\u000e\u0001\u000e" +
                    "\u0000\u0000\u000f\u0000\u0002\u0004\u0006\b\n\f\u000e\u0010\u0012\u0014" +
                    "\u0016\u0018\u001a\u001c\u0000\u0003\u0001\u0000\f\r\u0001\u0000\b\t\u0001" +
                    "\u0000\u0011\u0014\u008e\u0000\u001f\u0001\u0000\u0000\u0000\u0002$\u0001" +
                    "\u0000\u0000\u0000\u00044\u0001\u0000\u0000\u0000\u0006?\u0001\u0000\u0000" +
                    "\u0000\bD\u0001\u0000\u0000\u0000\nH\u0001\u0000\u0000\u0000\fV\u0001" +
                    "\u0000\u0000\u0000\u000e\\\u0001\u0000\u0000\u0000\u0010g\u0001\u0000" +
                    "\u0000\u0000\u0012k\u0001\u0000\u0000\u0000\u0014m\u0001\u0000\u0000\u0000" +
                    "\u0016p\u0001\u0000\u0000\u0000\u0018t\u0001\u0000\u0000\u0000\u001a~" +
                    "\u0001\u0000\u0000\u0000\u001c\u0084\u0001\u0000\u0000\u0000\u001e \u0003" +
                    "\u0002\u0001\u0000\u001f\u001e\u0001\u0000\u0000\u0000 !\u0001\u0000\u0000" +
                    "\u0000!\u001f\u0001\u0000\u0000\u0000!\"\u0001\u0000\u0000\u0000\"\u0001" +
                    "\u0001\u0000\u0000\u0000#%\u0005\u000b\u0000\u0000$#\u0001\u0000\u0000" +
                    "\u0000$%\u0001\u0000\u0000\u0000%&\u0001\u0000\u0000\u0000&(\u0007\u0000" +
                    "\u0000\u0000\')\u0003\u001c\u000e\u0000(\'\u0001\u0000\u0000\u0000()\u0001" +
                    "\u0000\u0000\u0000)*\u0001\u0000\u0000\u0000*+\u0005\u0001\u0000\u0000" +
                    "+,\u0003\u0004\u0002\u0000,-\u0005\u0002\u0000\u0000-\u0003\u0001\u0000" +
                    "\u0000\u0000.0\u0003\u0006\u0003\u0000/1\u0005\u0003\u0000\u00000/\u0001" +
                    "\u0000\u0000\u000001\u0001\u0000\u0000\u000013\u0001\u0000\u0000\u0000" +
                    "2.\u0001\u0000\u0000\u000036\u0001\u0000\u0000\u000042\u0001\u0000\u0000" +
                    "\u000045\u0001\u0000\u0000\u00005\u0005\u0001\u0000\u0000\u000064\u0001" +
                    "\u0000\u0000\u00007@\u0003\u0014\n\u00008@\u0003\u000e\u0007\u00009@\u0003" +
                    "\b\u0004\u0000:;\u0003\u001c\u000e\u0000;<\u0005\u0004\u0000\u0000<=\u0003" +
                    "\u001c\u000e\u0000=@\u0001\u0000\u0000\u0000>@\u0003\u001a\r\u0000?7\u0001" +
                    "\u0000\u0000\u0000?8\u0001\u0000\u0000\u0000?9\u0001\u0000\u0000\u0000" +
                    "?:\u0001\u0000\u0000\u0000?>\u0001\u0000\u0000\u0000@\u0007\u0001\u0000" +
                    "\u0000\u0000AE\u0003\u0002\u0001\u0000BE\u0005\u000e\u0000\u0000CE\u0005" +
                    "\u000f\u0000\u0000DA\u0001\u0000\u0000\u0000DB\u0001\u0000\u0000\u0000" +
                    "DC\u0001\u0000\u0000\u0000EF\u0001\u0000\u0000\u0000FG\u0003\n\u0005\u0000" +
                    "G\t\u0001\u0000\u0000\u0000HJ\u0005\u0005\u0000\u0000IK\u0003\f\u0006" +
                    "\u0000JI\u0001\u0000\u0000\u0000JK\u0001\u0000\u0000\u0000KL\u0001\u0000" +
                    "\u0000\u0000LM\u0005\u0006\u0000\u0000M\u000b\u0001\u0000\u0000\u0000" +
                    "NQ\u0003\u001c\u000e\u0000OP\u0005\u0004\u0000\u0000PR\u0003\u001c\u000e" +
                    "\u0000QO\u0001\u0000\u0000\u0000QR\u0001\u0000\u0000\u0000RT\u0001\u0000" +
                    "\u0000\u0000SU\u0005\u0007\u0000\u0000TS\u0001\u0000\u0000\u0000TU\u0001" +
                    "\u0000\u0000\u0000UW\u0001\u0000\u0000\u0000VN\u0001\u0000\u0000\u0000" +
                    "WX\u0001\u0000\u0000\u0000XV\u0001\u0000\u0000\u0000XY\u0001\u0000\u0000" +
                    "\u0000Y\r\u0001\u0000\u0000\u0000Z]\u0003\u0016\u000b\u0000[]\u0003\u001a" +
                    "\r\u0000\\Z\u0001\u0000\u0000\u0000\\[\u0001\u0000\u0000\u0000]^\u0001" +
                    "\u0000\u0000\u0000^`\u0003\u0010\b\u0000_a\u0003\n\u0005\u0000`_\u0001" +
                    "\u0000\u0000\u0000`a\u0001\u0000\u0000\u0000a\u000f\u0001\u0000\u0000" +
                    "\u0000be\u0003\u0012\t\u0000cf\u0003\u0016\u000b\u0000df\u0003\u001a\r" +
                    "\u0000ec\u0001\u0000\u0000\u0000ed\u0001\u0000\u0000\u0000fh\u0001\u0000" +
                    "\u0000\u0000gb\u0001\u0000\u0000\u0000hi\u0001\u0000\u0000\u0000ig\u0001" +
                    "\u0000\u0000\u0000ij\u0001\u0000\u0000\u0000j\u0011\u0001\u0000\u0000" +
                    "\u0000kl\u0007\u0001\u0000\u0000l\u0013\u0001\u0000\u0000\u0000mn\u0003" +
                    "\u0016\u000b\u0000no\u0003\n\u0005\u0000o\u0015\u0001\u0000\u0000\u0000" +
                    "pr\u0003\u001c\u000e\u0000qs\u0003\u0018\f\u0000rq\u0001\u0000\u0000\u0000" +
                    "rs\u0001\u0000\u0000\u0000s\u0017\u0001\u0000\u0000\u0000tu\u0005\n\u0000" +
                    "\u0000ux\u0003\u001c\u000e\u0000vw\u0005\n\u0000\u0000wy\u0003\u001c\u000e" +
                    "\u0000xv\u0001\u0000\u0000\u0000xy\u0001\u0000\u0000\u0000y\u0019\u0001" +
                    "\u0000\u0000\u0000z|\u0005\u0010\u0000\u0000{}\u0003\u001c\u000e\u0000" +
                    "|{\u0001\u0000\u0000\u0000|}\u0001\u0000\u0000\u0000}\u007f\u0001\u0000" +
                    "\u0000\u0000~z\u0001\u0000\u0000\u0000~\u007f\u0001\u0000\u0000\u0000" +
                    "\u007f\u0080\u0001\u0000\u0000\u0000\u0080\u0081\u0005\u0001\u0000\u0000" +
                    "\u0081\u0082\u0003\u0004\u0002\u0000\u0082\u0083\u0005\u0002\u0000\u0000" +
                    "\u0083\u001b\u0001\u0000\u0000\u0000\u0084\u0085\u0007\u0002\u0000\u0000" +
                    "\u0085\u001d\u0001\u0000\u0000\u0000\u0013!$(04?DJQTX\\`eirx|~";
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

    public DOTParser(TokenStream input) {
        super(input);
        _interp = new ParserATNSimulator(this, _ATN, _decisionToDFA, _sharedContextCache);
    }

    private static String[] makeRuleNames() {
        return new String[]{
                "props", "graph", "stmt_list", "stmt", "attr_stmt", "attr_list", "a_list",
                "edge_stmt", "edgeRHS", "edgeop", "node_stmt", "node_id", "port", "subgraph",
                "id"
        };
    }

    private static String[] makeLiteralNames() {
        return new String[]{
                null, "'{'", "'}'", "';'", "'='", "'['", "']'", "','", "'->'", "'--'",
                "':'"
        };
    }

    private static String[] makeSymbolicNames() {
        return new String[]{
                null, null, null, null, null, null, null, null, null, null, null, "STRICT",
                "GRAPH", "DIGRAPH", "NODE", "EDGE", "SUBGRAPH", "ID", "NUMBER", "STRING",
                "HTML_STRING", "PREPROC", "NW"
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
        return "DOT.g4";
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
                setState(31);
                _errHandler.sync(this);
                _la = _input.LA(1);
                do {
                    {
                        {
                            setState(30);
                            graph();
                        }
                    }
                    setState(33);
                    _errHandler.sync(this);
                    _la = _input.LA(1);
                } while ((((_la) & ~0x3f) == 0 && ((1L << _la) & 14336L) != 0));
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

    public final GraphContext graph() throws RecognitionException {
        GraphContext _localctx = new GraphContext(_ctx, getState());
        enterRule(_localctx, 2, RULE_graph);
        int _la;
        try {
            enterOuterAlt(_localctx, 1);
            {
                setState(36);
                _errHandler.sync(this);
                _la = _input.LA(1);
                if (_la == STRICT) {
                    {
                        setState(35);
                        match(STRICT);
                    }
                }

                setState(38);
                _la = _input.LA(1);
                if (!(_la == GRAPH || _la == DIGRAPH)) {
                    _errHandler.recoverInline(this);
                } else {
                    if (_input.LA(1) == Token.EOF) matchedEOF = true;
                    _errHandler.reportMatch(this);
                    consume();
                }
                setState(40);
                _errHandler.sync(this);
                _la = _input.LA(1);
                if ((((_la) & ~0x3f) == 0 && ((1L << _la) & 1966080L) != 0)) {
                    {
                        setState(39);
                        id();
                    }
                }

                setState(42);
                match(T__0);
                setState(43);
                stmt_list();
                setState(44);
                match(T__1);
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

    public final Stmt_listContext stmt_list() throws RecognitionException {
        Stmt_listContext _localctx = new Stmt_listContext(_ctx, getState());
        enterRule(_localctx, 4, RULE_stmt_list);
        int _la;
        try {
            enterOuterAlt(_localctx, 1);
            {
                setState(52);
                _errHandler.sync(this);
                _la = _input.LA(1);
                while ((((_la) & ~0x3f) == 0 && ((1L << _la) & 2095106L) != 0)) {
                    {
                        {
                            setState(46);
                            stmt();
                            setState(48);
                            _errHandler.sync(this);
                            _la = _input.LA(1);
                            if (_la == T__2) {
                                {
                                    setState(47);
                                    match(T__2);
                                }
                            }

                        }
                    }
                    setState(54);
                    _errHandler.sync(this);
                    _la = _input.LA(1);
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

    public final StmtContext stmt() throws RecognitionException {
        StmtContext _localctx = new StmtContext(_ctx, getState());
        enterRule(_localctx, 6, RULE_stmt);
        try {
            setState(63);
            _errHandler.sync(this);
            switch (getInterpreter().adaptivePredict(_input, 5, _ctx)) {
                case 1:
                    enterOuterAlt(_localctx, 1);
                {
                    setState(55);
                    node_stmt();
                }
                break;
                case 2:
                    enterOuterAlt(_localctx, 2);
                {
                    setState(56);
                    edge_stmt();
                }
                break;
                case 3:
                    enterOuterAlt(_localctx, 3);
                {
                    setState(57);
                    attr_stmt();
                }
                break;
                case 4:
                    enterOuterAlt(_localctx, 4);
                {
                    setState(58);
                    id();
                    setState(59);
                    match(T__3);
                    setState(60);
                    id();
                }
                break;
                case 5:
                    enterOuterAlt(_localctx, 5);
                {
                    setState(62);
                    subgraph();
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

    public final Attr_stmtContext attr_stmt() throws RecognitionException {
        Attr_stmtContext _localctx = new Attr_stmtContext(_ctx, getState());
        enterRule(_localctx, 8, RULE_attr_stmt);
        try {
            enterOuterAlt(_localctx, 1);
            {
                setState(68);
                _errHandler.sync(this);
                switch (_input.LA(1)) {
                    case STRICT:
                    case GRAPH:
                    case DIGRAPH: {
                        setState(65);
                        graph();
                    }
                    break;
                    case NODE: {
                        setState(66);
                        match(NODE);
                    }
                    break;
                    case EDGE: {
                        setState(67);
                        match(EDGE);
                    }
                    break;
                    default:
                        throw new NoViableAltException(this);
                }
                setState(70);
                attr_list();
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

    public final Attr_listContext attr_list() throws RecognitionException {
        Attr_listContext _localctx = new Attr_listContext(_ctx, getState());
        enterRule(_localctx, 10, RULE_attr_list);
        int _la;
        try {
            enterOuterAlt(_localctx, 1);
            {
                {
                    setState(72);
                    match(T__4);
                    setState(74);
                    _errHandler.sync(this);
                    _la = _input.LA(1);
                    if ((((_la) & ~0x3f) == 0 && ((1L << _la) & 1966080L) != 0)) {
                        {
                            setState(73);
                            a_list();
                        }
                    }

                    setState(76);
                    match(T__5);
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

    public final A_listContext a_list() throws RecognitionException {
        A_listContext _localctx = new A_listContext(_ctx, getState());
        enterRule(_localctx, 12, RULE_a_list);
        int _la;
        try {
            enterOuterAlt(_localctx, 1);
            {
                setState(86);
                _errHandler.sync(this);
                _la = _input.LA(1);
                do {
                    {
                        {
                            setState(78);
                            id();
                            setState(81);
                            _errHandler.sync(this);
                            _la = _input.LA(1);
                            if (_la == T__3) {
                                {
                                    setState(79);
                                    match(T__3);
                                    setState(80);
                                    id();
                                }
                            }

                            setState(84);
                            _errHandler.sync(this);
                            _la = _input.LA(1);
                            if (_la == T__6) {
                                {
                                    setState(83);
                                    match(T__6);
                                }
                            }

                        }
                    }
                    setState(88);
                    _errHandler.sync(this);
                    _la = _input.LA(1);
                } while ((((_la) & ~0x3f) == 0 && ((1L << _la) & 1966080L) != 0));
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

    public final Edge_stmtContext edge_stmt() throws RecognitionException {
        Edge_stmtContext _localctx = new Edge_stmtContext(_ctx, getState());
        enterRule(_localctx, 14, RULE_edge_stmt);
        int _la;
        try {
            enterOuterAlt(_localctx, 1);
            {
                setState(92);
                _errHandler.sync(this);
                switch (_input.LA(1)) {
                    case ID:
                    case NUMBER:
                    case STRING:
                    case HTML_STRING: {
                        setState(90);
                        node_id();
                    }
                    break;
                    case T__0:
                    case SUBGRAPH: {
                        setState(91);
                        subgraph();
                    }
                    break;
                    default:
                        throw new NoViableAltException(this);
                }
                setState(94);
                edgeRHS();
                setState(96);
                _errHandler.sync(this);
                _la = _input.LA(1);
                if (_la == T__4) {
                    {
                        setState(95);
                        attr_list();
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

    public final EdgeRHSContext edgeRHS() throws RecognitionException {
        EdgeRHSContext _localctx = new EdgeRHSContext(_ctx, getState());
        enterRule(_localctx, 16, RULE_edgeRHS);
        int _la;
        try {
            enterOuterAlt(_localctx, 1);
            {
                setState(103);
                _errHandler.sync(this);
                _la = _input.LA(1);
                do {
                    {
                        {
                            setState(98);
                            edgeop();
                            setState(101);
                            _errHandler.sync(this);
                            switch (_input.LA(1)) {
                                case ID:
                                case NUMBER:
                                case STRING:
                                case HTML_STRING: {
                                    setState(99);
                                    node_id();
                                }
                                break;
                                case T__0:
                                case SUBGRAPH: {
                                    setState(100);
                                    subgraph();
                                }
                                break;
                                default:
                                    throw new NoViableAltException(this);
                            }
                        }
                    }
                    setState(105);
                    _errHandler.sync(this);
                    _la = _input.LA(1);
                } while (_la == T__7 || _la == T__8);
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

    public final EdgeopContext edgeop() throws RecognitionException {
        EdgeopContext _localctx = new EdgeopContext(_ctx, getState());
        enterRule(_localctx, 18, RULE_edgeop);
        int _la;
        try {
            enterOuterAlt(_localctx, 1);
            {
                setState(107);
                _la = _input.LA(1);
                if (!(_la == T__7 || _la == T__8)) {
                    _errHandler.recoverInline(this);
                } else {
                    if (_input.LA(1) == Token.EOF) matchedEOF = true;
                    _errHandler.reportMatch(this);
                    consume();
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

    public final Node_stmtContext node_stmt() throws RecognitionException {
        Node_stmtContext _localctx = new Node_stmtContext(_ctx, getState());
        enterRule(_localctx, 20, RULE_node_stmt);
        try {
            enterOuterAlt(_localctx, 1);
            {
                setState(109);
                node_id();
                setState(110);
                attr_list();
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

    public final Node_idContext node_id() throws RecognitionException {
        Node_idContext _localctx = new Node_idContext(_ctx, getState());
        enterRule(_localctx, 22, RULE_node_id);
        int _la;
        try {
            enterOuterAlt(_localctx, 1);
            {
                setState(112);
                id();
                setState(114);
                _errHandler.sync(this);
                _la = _input.LA(1);
                if (_la == T__9) {
                    {
                        setState(113);
                        port();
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

    public final PortContext port() throws RecognitionException {
        PortContext _localctx = new PortContext(_ctx, getState());
        enterRule(_localctx, 24, RULE_port);
        int _la;
        try {
            enterOuterAlt(_localctx, 1);
            {
                setState(116);
                match(T__9);
                setState(117);
                id();
                setState(120);
                _errHandler.sync(this);
                _la = _input.LA(1);
                if (_la == T__9) {
                    {
                        setState(118);
                        match(T__9);
                        setState(119);
                        id();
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

    public final SubgraphContext subgraph() throws RecognitionException {
        SubgraphContext _localctx = new SubgraphContext(_ctx, getState());
        enterRule(_localctx, 26, RULE_subgraph);
        int _la;
        try {
            enterOuterAlt(_localctx, 1);
            {
                setState(126);
                _errHandler.sync(this);
                _la = _input.LA(1);
                if (_la == SUBGRAPH) {
                    {
                        setState(122);
                        match(SUBGRAPH);
                        setState(124);
                        _errHandler.sync(this);
                        _la = _input.LA(1);
                        if ((((_la) & ~0x3f) == 0 && ((1L << _la) & 1966080L) != 0)) {
                            {
                                setState(123);
                                id();
                            }
                        }

                    }
                }

                setState(128);
                match(T__0);
                setState(129);
                stmt_list();
                setState(130);
                match(T__1);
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

    public final IdContext id() throws RecognitionException {
        IdContext _localctx = new IdContext(_ctx, getState());
        enterRule(_localctx, 28, RULE_id);
        int _la;
        try {
            enterOuterAlt(_localctx, 1);
            {
                setState(132);
                _la = _input.LA(1);
                if (!((((_la) & ~0x3f) == 0 && ((1L << _la) & 1966080L) != 0))) {
                    _errHandler.recoverInline(this);
                } else {
                    if (_input.LA(1) == Token.EOF) matchedEOF = true;
                    _errHandler.reportMatch(this);
                    consume();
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
    public static class PropsContext extends ParserRuleContext {
        public PropsContext(ParserRuleContext parent, int invokingState) {
            super(parent, invokingState);
        }

        public List<GraphContext> graph() {
            return getRuleContexts(GraphContext.class);
        }

        public GraphContext graph(int i) {
            return getRuleContext(GraphContext.class, i);
        }

        @Override
        public int getRuleIndex() {
            return RULE_props;
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).enterProps(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).exitProps(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof DOTVisitor) return ((DOTVisitor<? extends T>) visitor).visitProps(this);
            else return visitor.visitChildren(this);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class GraphContext extends ParserRuleContext {
        public GraphContext(ParserRuleContext parent, int invokingState) {
            super(parent, invokingState);
        }

        public Stmt_listContext stmt_list() {
            return getRuleContext(Stmt_listContext.class, 0);
        }

        public TerminalNode GRAPH() {
            return getToken(DOTParser.GRAPH, 0);
        }

        public TerminalNode DIGRAPH() {
            return getToken(DOTParser.DIGRAPH, 0);
        }

        public TerminalNode STRICT() {
            return getToken(DOTParser.STRICT, 0);
        }

        public IdContext id() {
            return getRuleContext(IdContext.class, 0);
        }

        @Override
        public int getRuleIndex() {
            return RULE_graph;
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).enterGraph(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).exitGraph(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof DOTVisitor) return ((DOTVisitor<? extends T>) visitor).visitGraph(this);
            else return visitor.visitChildren(this);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class Stmt_listContext extends ParserRuleContext {
        public Stmt_listContext(ParserRuleContext parent, int invokingState) {
            super(parent, invokingState);
        }

        public List<StmtContext> stmt() {
            return getRuleContexts(StmtContext.class);
        }

        public StmtContext stmt(int i) {
            return getRuleContext(StmtContext.class, i);
        }

        @Override
        public int getRuleIndex() {
            return RULE_stmt_list;
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).enterStmt_list(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).exitStmt_list(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof DOTVisitor) return ((DOTVisitor<? extends T>) visitor).visitStmt_list(this);
            else return visitor.visitChildren(this);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class StmtContext extends ParserRuleContext {
        public StmtContext(ParserRuleContext parent, int invokingState) {
            super(parent, invokingState);
        }

        public Node_stmtContext node_stmt() {
            return getRuleContext(Node_stmtContext.class, 0);
        }

        public Edge_stmtContext edge_stmt() {
            return getRuleContext(Edge_stmtContext.class, 0);
        }

        public Attr_stmtContext attr_stmt() {
            return getRuleContext(Attr_stmtContext.class, 0);
        }

        public List<IdContext> id() {
            return getRuleContexts(IdContext.class);
        }

        public IdContext id(int i) {
            return getRuleContext(IdContext.class, i);
        }

        public SubgraphContext subgraph() {
            return getRuleContext(SubgraphContext.class, 0);
        }

        @Override
        public int getRuleIndex() {
            return RULE_stmt;
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).enterStmt(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).exitStmt(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof DOTVisitor) return ((DOTVisitor<? extends T>) visitor).visitStmt(this);
            else return visitor.visitChildren(this);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class Attr_stmtContext extends ParserRuleContext {
        public Attr_stmtContext(ParserRuleContext parent, int invokingState) {
            super(parent, invokingState);
        }

        public Attr_listContext attr_list() {
            return getRuleContext(Attr_listContext.class, 0);
        }

        public GraphContext graph() {
            return getRuleContext(GraphContext.class, 0);
        }

        public TerminalNode NODE() {
            return getToken(DOTParser.NODE, 0);
        }

        public TerminalNode EDGE() {
            return getToken(DOTParser.EDGE, 0);
        }

        @Override
        public int getRuleIndex() {
            return RULE_attr_stmt;
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).enterAttr_stmt(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).exitAttr_stmt(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof DOTVisitor) return ((DOTVisitor<? extends T>) visitor).visitAttr_stmt(this);
            else return visitor.visitChildren(this);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class Attr_listContext extends ParserRuleContext {
        public Attr_listContext(ParserRuleContext parent, int invokingState) {
            super(parent, invokingState);
        }

        public A_listContext a_list() {
            return getRuleContext(A_listContext.class, 0);
        }

        @Override
        public int getRuleIndex() {
            return RULE_attr_list;
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).enterAttr_list(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).exitAttr_list(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof DOTVisitor) return ((DOTVisitor<? extends T>) visitor).visitAttr_list(this);
            else return visitor.visitChildren(this);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class A_listContext extends ParserRuleContext {
        public A_listContext(ParserRuleContext parent, int invokingState) {
            super(parent, invokingState);
        }

        public List<IdContext> id() {
            return getRuleContexts(IdContext.class);
        }

        public IdContext id(int i) {
            return getRuleContext(IdContext.class, i);
        }

        @Override
        public int getRuleIndex() {
            return RULE_a_list;
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).enterA_list(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).exitA_list(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof DOTVisitor) return ((DOTVisitor<? extends T>) visitor).visitA_list(this);
            else return visitor.visitChildren(this);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class Edge_stmtContext extends ParserRuleContext {
        public Edge_stmtContext(ParserRuleContext parent, int invokingState) {
            super(parent, invokingState);
        }

        public EdgeRHSContext edgeRHS() {
            return getRuleContext(EdgeRHSContext.class, 0);
        }

        public Node_idContext node_id() {
            return getRuleContext(Node_idContext.class, 0);
        }

        public SubgraphContext subgraph() {
            return getRuleContext(SubgraphContext.class, 0);
        }

        public Attr_listContext attr_list() {
            return getRuleContext(Attr_listContext.class, 0);
        }

        @Override
        public int getRuleIndex() {
            return RULE_edge_stmt;
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).enterEdge_stmt(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).exitEdge_stmt(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof DOTVisitor) return ((DOTVisitor<? extends T>) visitor).visitEdge_stmt(this);
            else return visitor.visitChildren(this);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class EdgeRHSContext extends ParserRuleContext {
        public EdgeRHSContext(ParserRuleContext parent, int invokingState) {
            super(parent, invokingState);
        }

        public List<EdgeopContext> edgeop() {
            return getRuleContexts(EdgeopContext.class);
        }

        public EdgeopContext edgeop(int i) {
            return getRuleContext(EdgeopContext.class, i);
        }

        public List<Node_idContext> node_id() {
            return getRuleContexts(Node_idContext.class);
        }

        public Node_idContext node_id(int i) {
            return getRuleContext(Node_idContext.class, i);
        }

        public List<SubgraphContext> subgraph() {
            return getRuleContexts(SubgraphContext.class);
        }

        public SubgraphContext subgraph(int i) {
            return getRuleContext(SubgraphContext.class, i);
        }

        @Override
        public int getRuleIndex() {
            return RULE_edgeRHS;
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).enterEdgeRHS(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).exitEdgeRHS(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof DOTVisitor) return ((DOTVisitor<? extends T>) visitor).visitEdgeRHS(this);
            else return visitor.visitChildren(this);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class EdgeopContext extends ParserRuleContext {
        public EdgeopContext(ParserRuleContext parent, int invokingState) {
            super(parent, invokingState);
        }

        @Override
        public int getRuleIndex() {
            return RULE_edgeop;
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).enterEdgeop(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).exitEdgeop(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof DOTVisitor) return ((DOTVisitor<? extends T>) visitor).visitEdgeop(this);
            else return visitor.visitChildren(this);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class Node_stmtContext extends ParserRuleContext {
        public Node_stmtContext(ParserRuleContext parent, int invokingState) {
            super(parent, invokingState);
        }

        public Node_idContext node_id() {
            return getRuleContext(Node_idContext.class, 0);
        }

        public Attr_listContext attr_list() {
            return getRuleContext(Attr_listContext.class, 0);
        }

        @Override
        public int getRuleIndex() {
            return RULE_node_stmt;
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).enterNode_stmt(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).exitNode_stmt(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof DOTVisitor) return ((DOTVisitor<? extends T>) visitor).visitNode_stmt(this);
            else return visitor.visitChildren(this);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class Node_idContext extends ParserRuleContext {
        public Node_idContext(ParserRuleContext parent, int invokingState) {
            super(parent, invokingState);
        }

        public IdContext id() {
            return getRuleContext(IdContext.class, 0);
        }

        public PortContext port() {
            return getRuleContext(PortContext.class, 0);
        }

        @Override
        public int getRuleIndex() {
            return RULE_node_id;
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).enterNode_id(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).exitNode_id(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof DOTVisitor) return ((DOTVisitor<? extends T>) visitor).visitNode_id(this);
            else return visitor.visitChildren(this);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class PortContext extends ParserRuleContext {
        public PortContext(ParserRuleContext parent, int invokingState) {
            super(parent, invokingState);
        }

        public List<IdContext> id() {
            return getRuleContexts(IdContext.class);
        }

        public IdContext id(int i) {
            return getRuleContext(IdContext.class, i);
        }

        @Override
        public int getRuleIndex() {
            return RULE_port;
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).enterPort(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).exitPort(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof DOTVisitor) return ((DOTVisitor<? extends T>) visitor).visitPort(this);
            else return visitor.visitChildren(this);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class SubgraphContext extends ParserRuleContext {
        public SubgraphContext(ParserRuleContext parent, int invokingState) {
            super(parent, invokingState);
        }

        public Stmt_listContext stmt_list() {
            return getRuleContext(Stmt_listContext.class, 0);
        }

        public TerminalNode SUBGRAPH() {
            return getToken(DOTParser.SUBGRAPH, 0);
        }

        public IdContext id() {
            return getRuleContext(IdContext.class, 0);
        }

        @Override
        public int getRuleIndex() {
            return RULE_subgraph;
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).enterSubgraph(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).exitSubgraph(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof DOTVisitor) return ((DOTVisitor<? extends T>) visitor).visitSubgraph(this);
            else return visitor.visitChildren(this);
        }
    }

    @SuppressWarnings("CheckReturnValue")
    public static class IdContext extends ParserRuleContext {
        public IdContext(ParserRuleContext parent, int invokingState) {
            super(parent, invokingState);
        }

        public TerminalNode ID() {
            return getToken(DOTParser.ID, 0);
        }

        public TerminalNode STRING() {
            return getToken(DOTParser.STRING, 0);
        }

        public TerminalNode HTML_STRING() {
            return getToken(DOTParser.HTML_STRING, 0);
        }

        public TerminalNode NUMBER() {
            return getToken(DOTParser.NUMBER, 0);
        }

        @Override
        public int getRuleIndex() {
            return RULE_id;
        }

        @Override
        public void enterRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).enterId(this);
        }

        @Override
        public void exitRule(ParseTreeListener listener) {
            if (listener instanceof DOTListener) ((DOTListener) listener).exitId(this);
        }

        @Override
        public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
            if (visitor instanceof DOTVisitor) return ((DOTVisitor<? extends T>) visitor).visitId(this);
            else return visitor.visitChildren(this);
        }
    }
}