// Generated from F:/project/java/FXBD/src/main/java/com/xx/dot/DOT.g4 by ANTLR 4.13.2
package com.xx.antlr.dot;

import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.atn.ATN;
import org.antlr.v4.runtime.atn.ATNDeserializer;
import org.antlr.v4.runtime.atn.LexerATNSimulator;
import org.antlr.v4.runtime.atn.PredictionContextCache;
import org.antlr.v4.runtime.dfa.DFA;

@SuppressWarnings({"all", "warnings", "unchecked", "unused", "cast", "CheckReturnValue", "this-escape"})
public class DOTLexer extends Lexer {
    public static final int
            T__0 = 1, T__1 = 2, T__2 = 3, T__3 = 4, T__4 = 5, T__5 = 6, T__6 = 7, T__7 = 8, T__8 = 9,
            T__9 = 10, STRICT = 11, GRAPH = 12, DIGRAPH = 13, NODE = 14, EDGE = 15, SUBGRAPH = 16,
            ID = 17, NUMBER = 18, STRING = 19, HTML_STRING = 20, PREPROC = 21, NW = 22;
    public static final String[] ruleNames = makeRuleNames();
    /**
     * @deprecated Use {@link #VOCABULARY} instead.
     */
    @Deprecated
    public static final String[] tokenNames;
    public static final String _serializedATN =
            "\u0004\u0000\u0016\u00c3\u0006\uffff\uffff\u0002\u0000\u0007\u0000\u0002" +
                    "\u0001\u0007\u0001\u0002\u0002\u0007\u0002\u0002\u0003\u0007\u0003\u0002" +
                    "\u0004\u0007\u0004\u0002\u0005\u0007\u0005\u0002\u0006\u0007\u0006\u0002" +
                    "\u0007\u0007\u0007\u0002\b\u0007\b\u0002\t\u0007\t\u0002\n\u0007\n\u0002" +
                    "\u000b\u0007\u000b\u0002\f\u0007\f\u0002\r\u0007\r\u0002\u000e\u0007\u000e" +
                    "\u0002\u000f\u0007\u000f\u0002\u0010\u0007\u0010\u0002\u0011\u0007\u0011" +
                    "\u0002\u0012\u0007\u0012\u0002\u0013\u0007\u0013\u0002\u0014\u0007\u0014" +
                    "\u0002\u0015\u0007\u0015\u0002\u0016\u0007\u0016\u0002\u0017\u0007\u0017" +
                    "\u0002\u0018\u0007\u0018\u0001\u0000\u0001\u0000\u0001\u0001\u0001\u0001" +
                    "\u0001\u0002\u0001\u0002\u0001\u0003\u0001\u0003\u0001\u0004\u0001\u0004" +
                    "\u0001\u0005\u0001\u0005\u0001\u0006\u0001\u0006\u0001\u0007\u0001\u0007" +
                    "\u0001\u0007\u0001\b\u0001\b\u0001\b\u0001\t\u0001\t\u0001\n\u0001\n\u0001" +
                    "\n\u0001\n\u0001\n\u0001\n\u0001\n\u0001\u000b\u0001\u000b\u0001\u000b" +
                    "\u0001\u000b\u0001\u000b\u0001\u000b\u0001\f\u0001\f\u0001\f\u0001\f\u0001" +
                    "\f\u0001\f\u0001\f\u0001\f\u0001\r\u0001\r\u0001\r\u0001\r\u0001\r\u0001" +
                    "\u000e\u0001\u000e\u0001\u000e\u0001\u000e\u0001\u000e\u0001\u000f\u0001" +
                    "\u000f\u0001\u000f\u0001\u000f\u0001\u000f\u0001\u000f\u0001\u000f\u0001" +
                    "\u000f\u0001\u000f\u0001\u0010\u0001\u0010\u0001\u0010\u0005\u0010u\b" +
                    "\u0010\n\u0010\f\u0010x\t\u0010\u0001\u0011\u0001\u0011\u0001\u0012\u0003" +
                    "\u0012}\b\u0012\u0001\u0012\u0001\u0012\u0004\u0012\u0081\b\u0012\u000b" +
                    "\u0012\f\u0012\u0082\u0001\u0012\u0004\u0012\u0086\b\u0012\u000b\u0012" +
                    "\f\u0012\u0087\u0001\u0012\u0001\u0012\u0005\u0012\u008c\b\u0012\n\u0012" +
                    "\f\u0012\u008f\t\u0012\u0003\u0012\u0091\b\u0012\u0003\u0012\u0093\b\u0012" +
                    "\u0001\u0013\u0001\u0013\u0001\u0014\u0001\u0014\u0001\u0014\u0001\u0014" +
                    "\u0005\u0014\u009b\b\u0014\n\u0014\f\u0014\u009e\t\u0014\u0001\u0014\u0001" +
                    "\u0014\u0001\u0015\u0001\u0015\u0001\u0015\u0005\u0015\u00a5\b\u0015\n" +
                    "\u0015\f\u0015\u00a8\t\u0015\u0001\u0015\u0001\u0015\u0001\u0016\u0001" +
                    "\u0016\u0005\u0016\u00ae\b\u0016\n\u0016\f\u0016\u00b1\t\u0016\u0001\u0016" +
                    "\u0001\u0016\u0001\u0017\u0001\u0017\u0005\u0017\u00b7\b\u0017\n\u0017" +
                    "\f\u0017\u00ba\t\u0017\u0001\u0017\u0001\u0017\u0001\u0017\u0001\u0017" +
                    "\u0001\u0018\u0001\u0018\u0001\u0018\u0001\u0018\u0004\u009c\u00a6\u00af" +
                    "\u00b8\u0000\u0019\u0001\u0001\u0003\u0002\u0005\u0003\u0007\u0004\t\u0005" +
                    "\u000b\u0006\r\u0007\u000f\b\u0011\t\u0013\n\u0015\u000b\u0017\f\u0019" +
                    "\r\u001b\u000e\u001d\u000f\u001f\u0010!\u0011#\u0000%\u0012\'\u0000)\u0013" +
                    "+\u0014-\u0000/\u00151\u0016\u0001\u0000\u0013\u0002\u0000SSss\u0002\u0000" +
                    "TTtt\u0002\u0000RRrr\u0002\u0000IIii\u0002\u0000CCcc\u0002\u0000GGgg\u0002" +
                    "\u0000AAaa\u0002\u0000PPpp\u0002\u0000HHhh\u0002\u0000DDdd\u0002\u0000" +
                    "NNnn\u0002\u0000OOoo\u0002\u0000EEee\u0002\u0000UUuu\u0002\u0000BBbb\u0004" +
                    "\u0000AZ__az\u0080\u00ff\u0001\u000009\u0002\u0000<<>>\u0003\u0000\t\n" +
                    "\r\r  \u00cd\u0000\u0001\u0001\u0000\u0000\u0000\u0000\u0003\u0001\u0000" +
                    "\u0000\u0000\u0000\u0005\u0001\u0000\u0000\u0000\u0000\u0007\u0001\u0000" +
                    "\u0000\u0000\u0000\t\u0001\u0000\u0000\u0000\u0000\u000b\u0001\u0000\u0000" +
                    "\u0000\u0000\r\u0001\u0000\u0000\u0000\u0000\u000f\u0001\u0000\u0000\u0000" +
                    "\u0000\u0011\u0001\u0000\u0000\u0000\u0000\u0013\u0001\u0000\u0000\u0000" +
                    "\u0000\u0015\u0001\u0000\u0000\u0000\u0000\u0017\u0001\u0000\u0000\u0000" +
                    "\u0000\u0019\u0001\u0000\u0000\u0000\u0000\u001b\u0001\u0000\u0000\u0000" +
                    "\u0000\u001d\u0001\u0000\u0000\u0000\u0000\u001f\u0001\u0000\u0000\u0000" +
                    "\u0000!\u0001\u0000\u0000\u0000\u0000%\u0001\u0000\u0000\u0000\u0000)" +
                    "\u0001\u0000\u0000\u0000\u0000+\u0001\u0000\u0000\u0000\u0000/\u0001\u0000" +
                    "\u0000\u0000\u00001\u0001\u0000\u0000\u0000\u00013\u0001\u0000\u0000\u0000" +
                    "\u00035\u0001\u0000\u0000\u0000\u00057\u0001\u0000\u0000\u0000\u00079" +
                    "\u0001\u0000\u0000\u0000\t;\u0001\u0000\u0000\u0000\u000b=\u0001\u0000" +
                    "\u0000\u0000\r?\u0001\u0000\u0000\u0000\u000fA\u0001\u0000\u0000\u0000" +
                    "\u0011D\u0001\u0000\u0000\u0000\u0013G\u0001\u0000\u0000\u0000\u0015I" +
                    "\u0001\u0000\u0000\u0000\u0017P\u0001\u0000\u0000\u0000\u0019V\u0001\u0000" +
                    "\u0000\u0000\u001b^\u0001\u0000\u0000\u0000\u001dc\u0001\u0000\u0000\u0000" +
                    "\u001fh\u0001\u0000\u0000\u0000!q\u0001\u0000\u0000\u0000#y\u0001\u0000" +
                    "\u0000\u0000%|\u0001\u0000\u0000\u0000\'\u0094\u0001\u0000\u0000\u0000" +
                    ")\u0096\u0001\u0000\u0000\u0000+\u00a1\u0001\u0000\u0000\u0000-\u00ab" +
                    "\u0001\u0000\u0000\u0000/\u00b4\u0001\u0000\u0000\u00001\u00bf\u0001\u0000" +
                    "\u0000\u000034\u0005{\u0000\u00004\u0002\u0001\u0000\u0000\u000056\u0005" +
                    "}\u0000\u00006\u0004\u0001\u0000\u0000\u000078\u0005;\u0000\u00008\u0006" +
                    "\u0001\u0000\u0000\u00009:\u0005=\u0000\u0000:\b\u0001\u0000\u0000\u0000" +
                    ";<\u0005[\u0000\u0000<\n\u0001\u0000\u0000\u0000=>\u0005]\u0000\u0000" +
                    ">\f\u0001\u0000\u0000\u0000?@\u0005,\u0000\u0000@\u000e\u0001\u0000\u0000" +
                    "\u0000AB\u0005-\u0000\u0000BC\u0005>\u0000\u0000C\u0010\u0001\u0000\u0000" +
                    "\u0000DE\u0005-\u0000\u0000EF\u0005-\u0000\u0000F\u0012\u0001\u0000\u0000" +
                    "\u0000GH\u0005:\u0000\u0000H\u0014\u0001\u0000\u0000\u0000IJ\u0007\u0000" +
                    "\u0000\u0000JK\u0007\u0001\u0000\u0000KL\u0007\u0002\u0000\u0000LM\u0007" +
                    "\u0003\u0000\u0000MN\u0007\u0004\u0000\u0000NO\u0007\u0001\u0000\u0000" +
                    "O\u0016\u0001\u0000\u0000\u0000PQ\u0007\u0005\u0000\u0000QR\u0007\u0002" +
                    "\u0000\u0000RS\u0007\u0006\u0000\u0000ST\u0007\u0007\u0000\u0000TU\u0007" +
                    "\b\u0000\u0000U\u0018\u0001\u0000\u0000\u0000VW\u0007\t\u0000\u0000WX" +
                    "\u0007\u0003\u0000\u0000XY\u0007\u0005\u0000\u0000YZ\u0007\u0002\u0000" +
                    "\u0000Z[\u0007\u0006\u0000\u0000[\\\u0007\u0007\u0000\u0000\\]\u0007\b" +
                    "\u0000\u0000]\u001a\u0001\u0000\u0000\u0000^_\u0007\n\u0000\u0000_`\u0007" +
                    "\u000b\u0000\u0000`a\u0007\t\u0000\u0000ab\u0007\f\u0000\u0000b\u001c" +
                    "\u0001\u0000\u0000\u0000cd\u0007\f\u0000\u0000de\u0007\t\u0000\u0000e" +
                    "f\u0007\u0005\u0000\u0000fg\u0007\f\u0000\u0000g\u001e\u0001\u0000\u0000" +
                    "\u0000hi\u0007\u0000\u0000\u0000ij\u0007\r\u0000\u0000jk\u0007\u000e\u0000" +
                    "\u0000kl\u0007\u0005\u0000\u0000lm\u0007\u0002\u0000\u0000mn\u0007\u0006" +
                    "\u0000\u0000no\u0007\u0007\u0000\u0000op\u0007\b\u0000\u0000p \u0001\u0000" +
                    "\u0000\u0000qv\u0003#\u0011\u0000ru\u0003#\u0011\u0000su\u0003\'\u0013" +
                    "\u0000tr\u0001\u0000\u0000\u0000ts\u0001\u0000\u0000\u0000ux\u0001\u0000" +
                    "\u0000\u0000vt\u0001\u0000\u0000\u0000vw\u0001\u0000\u0000\u0000w\"\u0001" +
                    "\u0000\u0000\u0000xv\u0001\u0000\u0000\u0000yz\u0007\u000f\u0000\u0000" +
                    "z$\u0001\u0000\u0000\u0000{}\u0005-\u0000\u0000|{\u0001\u0000\u0000\u0000" +
                    "|}\u0001\u0000\u0000\u0000}\u0092\u0001\u0000\u0000\u0000~\u0080\u0005" +
                    ".\u0000\u0000\u007f\u0081\u0003\'\u0013\u0000\u0080\u007f\u0001\u0000" +
                    "\u0000\u0000\u0081\u0082\u0001\u0000\u0000\u0000\u0082\u0080\u0001\u0000" +
                    "\u0000\u0000\u0082\u0083\u0001\u0000\u0000\u0000\u0083\u0093\u0001\u0000" +
                    "\u0000\u0000\u0084\u0086\u0003\'\u0013\u0000\u0085\u0084\u0001\u0000\u0000" +
                    "\u0000\u0086\u0087\u0001\u0000\u0000\u0000\u0087\u0085\u0001\u0000\u0000" +
                    "\u0000\u0087\u0088\u0001\u0000\u0000\u0000\u0088\u0090\u0001\u0000\u0000" +
                    "\u0000\u0089\u008d\u0005.\u0000\u0000\u008a\u008c\u0003\'\u0013\u0000" +
                    "\u008b\u008a\u0001\u0000\u0000\u0000\u008c\u008f\u0001\u0000\u0000\u0000" +
                    "\u008d\u008b\u0001\u0000\u0000\u0000\u008d\u008e\u0001\u0000\u0000\u0000" +
                    "\u008e\u0091\u0001\u0000\u0000\u0000\u008f\u008d\u0001\u0000\u0000\u0000" +
                    "\u0090\u0089\u0001\u0000\u0000\u0000\u0090\u0091\u0001\u0000\u0000\u0000" +
                    "\u0091\u0093\u0001\u0000\u0000\u0000\u0092~\u0001\u0000\u0000\u0000\u0092" +
                    "\u0085\u0001\u0000\u0000\u0000\u0093&\u0001\u0000\u0000\u0000\u0094\u0095" +
                    "\u0007\u0010\u0000\u0000\u0095(\u0001\u0000\u0000\u0000\u0096\u009c\u0005" +
                    "\"\u0000\u0000\u0097\u0098\u0005\\\u0000\u0000\u0098\u009b\u0005\"\u0000" +
                    "\u0000\u0099\u009b\t\u0000\u0000\u0000\u009a\u0097\u0001\u0000\u0000\u0000" +
                    "\u009a\u0099\u0001\u0000\u0000\u0000\u009b\u009e\u0001\u0000\u0000\u0000" +
                    "\u009c\u009d\u0001\u0000\u0000\u0000\u009c\u009a\u0001\u0000\u0000\u0000" +
                    "\u009d\u009f\u0001\u0000\u0000\u0000\u009e\u009c\u0001\u0000\u0000\u0000" +
                    "\u009f\u00a0\u0005\"\u0000\u0000\u00a0*\u0001\u0000\u0000\u0000\u00a1" +
                    "\u00a6\u0005<\u0000\u0000\u00a2\u00a5\u0003-\u0016\u0000\u00a3\u00a5\b" +
                    "\u0011\u0000\u0000\u00a4\u00a2\u0001\u0000\u0000\u0000\u00a4\u00a3\u0001" +
                    "\u0000\u0000\u0000\u00a5\u00a8\u0001\u0000\u0000\u0000\u00a6\u00a7\u0001" +
                    "\u0000\u0000\u0000\u00a6\u00a4\u0001\u0000\u0000\u0000\u00a7\u00a9\u0001" +
                    "\u0000\u0000\u0000\u00a8\u00a6\u0001\u0000\u0000\u0000\u00a9\u00aa\u0005" +
                    ">\u0000\u0000\u00aa,\u0001\u0000\u0000\u0000\u00ab\u00af\u0005<\u0000" +
                    "\u0000\u00ac\u00ae\t\u0000\u0000\u0000\u00ad\u00ac\u0001\u0000\u0000\u0000" +
                    "\u00ae\u00b1\u0001\u0000\u0000\u0000\u00af\u00b0\u0001\u0000\u0000\u0000" +
                    "\u00af\u00ad\u0001\u0000\u0000\u0000\u00b0\u00b2\u0001\u0000\u0000\u0000" +
                    "\u00b1\u00af\u0001\u0000\u0000\u0000\u00b2\u00b3\u0005>\u0000\u0000\u00b3" +
                    ".\u0001\u0000\u0000\u0000\u00b4\u00b8\u0005#\u0000\u0000\u00b5\u00b7\t" +
                    "\u0000\u0000\u0000\u00b6\u00b5\u0001\u0000\u0000\u0000\u00b7\u00ba\u0001" +
                    "\u0000\u0000\u0000\u00b8\u00b9\u0001\u0000\u0000\u0000\u00b8\u00b6\u0001" +
                    "\u0000\u0000\u0000\u00b9\u00bb\u0001\u0000\u0000\u0000\u00ba\u00b8\u0001" +
                    "\u0000\u0000\u0000\u00bb\u00bc\u0005\n\u0000\u0000\u00bc\u00bd\u0001\u0000" +
                    "\u0000\u0000\u00bd\u00be\u0006\u0017\u0000\u0000\u00be0\u0001\u0000\u0000" +
                    "\u0000\u00bf\u00c0\u0007\u0012\u0000\u0000\u00c0\u00c1\u0001\u0000\u0000" +
                    "\u0000\u00c1\u00c2\u0006\u0018\u0000\u0000\u00c22\u0001\u0000\u0000\u0000" +
                    "\u000f\u0000tv|\u0082\u0087\u008d\u0090\u0092\u009a\u009c\u00a4\u00a6" +
                    "\u00af\u00b8\u0001\u0006\u0000\u0000";
    public static final ATN _ATN =
            new ATNDeserializer().deserialize(_serializedATN.toCharArray());
    protected static final DFA[] _decisionToDFA;
    protected static final PredictionContextCache _sharedContextCache =
            new PredictionContextCache();
    private static final String[] _LITERAL_NAMES = makeLiteralNames();
    private static final String[] _SYMBOLIC_NAMES = makeSymbolicNames();
    public static final Vocabulary VOCABULARY = new VocabularyImpl(_LITERAL_NAMES, _SYMBOLIC_NAMES);
    public static String[] channelNames = {
            "DEFAULT_TOKEN_CHANNEL", "HIDDEN"
    };
    public static String[] modeNames = {
            "DEFAULT_MODE"
    };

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

    public DOTLexer(CharStream input) {
        super(input);
        _interp = new LexerATNSimulator(this, _ATN, _decisionToDFA, _sharedContextCache);
    }

    private static String[] makeRuleNames() {
        return new String[]{
                "T__0", "T__1", "T__2", "T__3", "T__4", "T__5", "T__6", "T__7", "T__8",
                "T__9", "STRICT", "GRAPH", "DIGRAPH", "NODE", "EDGE", "SUBGRAPH", "ID",
                "LETTER", "NUMBER", "DIGIT", "STRING", "HTML_STRING", "TAG", "PREPROC",
                "NW"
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
    public String[] getChannelNames() {
        return channelNames;
    }

    @Override
    public String[] getModeNames() {
        return modeNames;
    }

    @Override
    public ATN getATN() {
        return _ATN;
    }
}