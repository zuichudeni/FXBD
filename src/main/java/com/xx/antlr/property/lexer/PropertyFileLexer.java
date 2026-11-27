// Generated from F:/project/java/FXBD/src/main/java/com/xx/property/lexer/PropertyFile.g4 by ANTLR 4.13.2
package com.xx.antlr.property.lexer;

import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.atn.ATN;
import org.antlr.v4.runtime.atn.ATNDeserializer;
import org.antlr.v4.runtime.atn.LexerATNSimulator;
import org.antlr.v4.runtime.atn.PredictionContextCache;
import org.antlr.v4.runtime.dfa.DFA;

@SuppressWarnings({"all", "warnings", "unchecked", "unused", "cast", "CheckReturnValue", "this-escape"})
public class PropertyFileLexer extends Lexer {
    public static final int
            T__0 = 1, T__1 = 2, T__2 = 3, ID = 4, STRING = 5, WS = 6;
    public static final String[] ruleNames = makeRuleNames();
    /**
     * @deprecated Use {@link #VOCABULARY} instead.
     */
    @Deprecated
    public static final String[] tokenNames;
    public static final String _serializedATN =
            "\u0004\u0000\u0006\'\u0006\uffff\uffff\u0002\u0000\u0007\u0000\u0002\u0001" +
                    "\u0007\u0001\u0002\u0002\u0007\u0002\u0002\u0003\u0007\u0003\u0002\u0004" +
                    "\u0007\u0004\u0002\u0005\u0007\u0005\u0001\u0000\u0001\u0000\u0001\u0001" +
                    "\u0001\u0001\u0001\u0002\u0001\u0002\u0001\u0003\u0004\u0003\u0015\b\u0003" +
                    "\u000b\u0003\f\u0003\u0016\u0001\u0004\u0001\u0004\u0001\u0004\u0001\u0004" +
                    "\u0005\u0004\u001d\b\u0004\n\u0004\f\u0004 \t\u0004\u0001\u0004\u0001" +
                    "\u0004\u0001\u0005\u0001\u0005\u0001\u0005\u0001\u0005\u0001\u001e\u0000" +
                    "\u0006\u0001\u0001\u0003\u0002\u0005\u0003\u0007\u0004\t\u0005\u000b\u0006" +
                    "\u0001\u0000\u0002\u0003\u0000AZ__az\u0001\u0000  )\u0000\u0001\u0001" +
                    "\u0000\u0000\u0000\u0000\u0003\u0001\u0000\u0000\u0000\u0000\u0005\u0001" +
                    "\u0000\u0000\u0000\u0000\u0007\u0001\u0000\u0000\u0000\u0000\t\u0001\u0000" +
                    "\u0000\u0000\u0000\u000b\u0001\u0000\u0000\u0000\u0001\r\u0001\u0000\u0000" +
                    "\u0000\u0003\u000f\u0001\u0000\u0000\u0000\u0005\u0011\u0001\u0000\u0000" +
                    "\u0000\u0007\u0014\u0001\u0000\u0000\u0000\t\u0018\u0001\u0000\u0000\u0000" +
                    "\u000b#\u0001\u0000\u0000\u0000\r\u000e\u0005=\u0000\u0000\u000e\u0002" +
                    "\u0001\u0000\u0000\u0000\u000f\u0010\u0005\r\u0000\u0000\u0010\u0004\u0001" +
                    "\u0000\u0000\u0000\u0011\u0012\u0005\n\u0000\u0000\u0012\u0006\u0001\u0000" +
                    "\u0000\u0000\u0013\u0015\u0007\u0000\u0000\u0000\u0014\u0013\u0001\u0000" +
                    "\u0000\u0000\u0015\u0016\u0001\u0000\u0000\u0000\u0016\u0014\u0001\u0000" +
                    "\u0000\u0000\u0016\u0017\u0001\u0000\u0000\u0000\u0017\b\u0001\u0000\u0000" +
                    "\u0000\u0018\u001e\u0005\"\u0000\u0000\u0019\u001a\u0005\\\u0000\u0000" +
                    "\u001a\u001d\u0005\"\u0000\u0000\u001b\u001d\t\u0000\u0000\u0000\u001c" +
                    "\u0019\u0001\u0000\u0000\u0000\u001c\u001b\u0001\u0000\u0000\u0000\u001d" +
                    " \u0001\u0000\u0000\u0000\u001e\u001f\u0001\u0000\u0000\u0000\u001e\u001c" +
                    "\u0001\u0000\u0000\u0000\u001f!\u0001\u0000\u0000\u0000 \u001e\u0001\u0000" +
                    "\u0000\u0000!\"\u0005\"\u0000\u0000\"\n\u0001\u0000\u0000\u0000#$\u0007" +
                    "\u0001\u0000\u0000$%\u0001\u0000\u0000\u0000%&\u0006\u0005\u0000\u0000" +
                    "&\f\u0001\u0000\u0000\u0000\u0004\u0000\u0016\u001c\u001e\u0001\u0006" +
                    "\u0000\u0000";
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

    public PropertyFileLexer(CharStream input) {
        super(input);
        _interp = new LexerATNSimulator(this, _ATN, _decisionToDFA, _sharedContextCache);
    }

    private static String[] makeRuleNames() {
        return new String[]{
                "T__0", "T__1", "T__2", "ID", "STRING", "WS"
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