package com.xx.UI.complex.textArea.view.dataFormat.filetype.common;

import com.xx.UI.complex.textArea.view.dataFormat.filetype.BDTextFileType;

import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 内置的 {@link SyntaxDefinition} 注册表。
 *
 * <p>每种 {@link BDTextFileType} 都对应一个定义（{@code PLAIN} 对应空定义）。
 * 定义只在类初始化时创建一次，之后不可变，可在任意线程读取。</p>
 */
public final class SyntaxDefinitions {

    private static final SyntaxDefinition PLAIN = SyntaxDefinition
            .builder(BDTextFileType.PLAIN)
            .displayName("Plain Text")
            .structure(SyntaxDefinition.Structure.PLAIN)
            .build();

    private static final Map<BDTextFileType, SyntaxDefinition> DEFINITIONS = createDefinitions();

    private SyntaxDefinitions() {
    }

    /** 返回所有文件类型的定义（不可修改，按枚举顺序）。 */
    public static SyntaxDefinition of(BDTextFileType fileType) {
        if (fileType == null) {
            return PLAIN;
        }
        return DEFINITIONS.getOrDefault(fileType, PLAIN);
    }

    /** 空定义：不产生任何 token。 */
    public static SyntaxDefinition plain() {
        return PLAIN;
    }

    private static Map<BDTextFileType, SyntaxDefinition> createDefinitions() {
        EnumMap<BDTextFileType, SyntaxDefinition> map = new EnumMap<>(BDTextFileType.class);
        map.put(BDTextFileType.PLAIN, PLAIN);
        map.put(BDTextFileType.JAVA, javaDefinition());
        map.put(BDTextFileType.JSON, jsonDefinition());
        map.put(BDTextFileType.XML, xmlDefinition(BDTextFileType.XML, "XML"));
        map.put(BDTextFileType.HTML, xmlDefinition(BDTextFileType.HTML, "HTML"));
        map.put(BDTextFileType.CSS, cssDefinition());
        map.put(BDTextFileType.JAVASCRIPT, javascriptDefinition());
        map.put(BDTextFileType.TYPESCRIPT, typescriptDefinition());
        map.put(BDTextFileType.PYTHON, pythonDefinition());
        map.put(BDTextFileType.SQL, sqlDefinition());
        map.put(BDTextFileType.MARKDOWN, markdownDefinition());
        map.put(BDTextFileType.YAML, yamlDefinition());
        map.put(BDTextFileType.PROPERTIES, propertiesDefinition());
        map.put(BDTextFileType.CSV, csvDefinition());
        map.put(BDTextFileType.SHELL, shellDefinition());
        map.put(BDTextFileType.C, cDefinition());
        map.put(BDTextFileType.CPP, cppDefinition());
        map.put(BDTextFileType.CSHARP, csharpDefinition());
        map.put(BDTextFileType.GO, goDefinition());
        map.put(BDTextFileType.RUST, rustDefinition());
        map.put(BDTextFileType.KOTLIN, kotlinDefinition());
        map.put(BDTextFileType.PHP, phpDefinition());
        map.put(BDTextFileType.RUBY, rubyDefinition());
        map.put(BDTextFileType.LUA, luaDefinition());
        map.put(BDTextFileType.TOML, tomlDefinition());
        map.put(BDTextFileType.INI, iniDefinition());
        map.put(BDTextFileType.BATCH, batchDefinition());
        map.put(BDTextFileType.LOG, logDefinition());
        map.put(BDTextFileType.DIFF, diffDefinition());
        return Collections.unmodifiableMap(map);
    }

    // ------------------------------------------------------------------
    // 构建辅助
    // ------------------------------------------------------------------

    private static SyntaxDefinition.Builder code(BDTextFileType fileType) {
        return SyntaxDefinition.builder(fileType).structure(SyntaxDefinition.Structure.CODE);
    }

    private static SyntaxDefinition.Quote dq(boolean escapes, boolean multiline) {
        return new SyntaxDefinition.Quote("\"", "\"", escapes, multiline);
    }

    private static SyntaxDefinition.Quote sq(boolean escapes, boolean multiline) {
        return new SyntaxDefinition.Quote("'", "'", escapes, multiline);
    }

    private static SyntaxDefinition.Quote tripleDq() {
        return new SyntaxDefinition.Quote("\"\"\"", "\"\"\"", true, true);
    }

    private static SyntaxDefinition.Quote tripleSq() {
        return new SyntaxDefinition.Quote("'''", "'''", true, true);
    }

    private static SyntaxDefinition.Quote backtick(boolean multiline) {
        return new SyntaxDefinition.Quote("`", "`", true, multiline);
    }

    private static Set<String> words(String... values) {
        LinkedHashSet<String> result = new LinkedHashSet<>();
        for (String value : values) {
            if (value != null && !value.isEmpty()) {
                result.add(value);
            }
        }
        return result;
    }

    // ------------------------------------------------------------------
    // 具体定义
    // ------------------------------------------------------------------

    private static SyntaxDefinition javaDefinition() {
        return code(BDTextFileType.JAVA)
                .lineComments("//")
                .blockComment("/*", "*/")
                .quotes(dq(true, false), sq(true, false))
                .annotationPrefix('@')
                .keywords(
                        "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char",
                        "class", "const", "continue", "default", "do", "double", "else", "enum",
                        "extends", "final", "finally", "float", "for", "goto", "if", "implements",
                        "import", "instanceof", "int", "interface", "long", "native", "new",
                        "package", "private", "protected", "public", "record", "return", "sealed",
                        "short", "static", "strictfp", "super", "switch", "synchronized", "this",
                        "throw", "throws", "transient", "try", "var", "void", "volatile", "while",
                        "yield", "true", "false", "null", "module", "open", "opens", "exports",
                        "requires", "provides", "uses", "to", "with", "transitive")
                .types(
                        "Boolean", "Byte", "Character", "Class", "Double", "Float", "Integer",
                        "Long", "Object", "Short", "String", "StringBuilder", "StringBuffer",
                        "CharSequence", "Number", "Math", "System", "List", "Map", "Set",
                        "Collection", "Optional", "Stream", "Exception", "RuntimeException",
                        "Throwable", "Error", "Thread", "Runnable", "Comparable", "Iterable",
                        "Iterator", "ArrayList", "HashMap", "HashSet", "LocalDate", "LocalDateTime")
                .capitalizedTypes(true)
                .dollarIdentifiers(true)
                .build();
    }

    private static SyntaxDefinition jsonDefinition() {
        return code(BDTextFileType.JSON)
                .lineComments("//")
                .blockComment("/*", "*/")
                .quotes(dq(true, false), sq(true, false))
                .keywords("true", "false", "null")
                .build();
    }

    private static SyntaxDefinition xmlDefinition(BDTextFileType fileType, String displayName) {
        return SyntaxDefinition.builder(fileType)
                .displayName(displayName)
                .structure(SyntaxDefinition.Structure.XML)
                .quotes(sq(false, true), dq(false, true))
                .build();
    }

    private static SyntaxDefinition cssDefinition() {
        return code(BDTextFileType.CSS)
                .blockComment("/*", "*/")
                .quotes(dq(true, false), sq(true, false))
                .annotationPrefix('@')
                .keywords(
                        "important", "inherit", "initial", "unset", "revert", "revert-layer",
                        "none", "auto", "normal", "bold", "italic", "underline", "block",
                        "inline", "inline-block", "flex", "grid", "absolute", "relative", "fixed",
                        "sticky", "static", "hidden", "visible", "transparent", "currentcolor",
                        "pointer", "center", "solid", "dashed", "dotted", "border-box",
                        "content-box", "from", "to", "and", "not", "only", "screen", "print")
                .build();
    }

    private static SyntaxDefinition javascriptDefinition() {
        return code(BDTextFileType.JAVASCRIPT)
                .lineComments("//")
                .blockComment("/*", "*/")
                .quotes(dq(true, false), sq(true, false), backtick(true))
                .annotationPrefix('@')
                .keywords(
                        "as", "async", "await", "break", "case", "catch", "class", "const",
                        "continue", "debugger", "default", "delete", "do", "else", "export",
                        "extends", "false", "finally", "for", "from", "function", "get", "if",
                        "import", "in", "instanceof", "let", "new", "null", "of", "return", "set",
                        "static", "super", "switch", "this", "throw", "true", "try", "typeof",
                        "undefined", "var", "void", "while", "with", "yield")
                .types(
                        "Array", "Boolean", "Date", "Error", "Function", "JSON", "Map", "Math",
                        "Number", "Object", "Promise", "RegExp", "Set", "String", "Symbol",
                        "WeakMap", "WeakSet", "Infinity", "NaN")
                .dollarIdentifiers(true)
                .build();
    }

    private static SyntaxDefinition typescriptDefinition() {
        return code(BDTextFileType.TYPESCRIPT)
                .lineComments("//")
                .blockComment("/*", "*/")
                .quotes(dq(true, false), sq(true, false), backtick(true))
                .annotationPrefix('@')
                .keywords(
                        "abstract", "any", "as", "asserts", "async", "await", "bigint", "boolean",
                        "break", "case", "catch", "class", "const", "continue", "debugger",
                        "declare", "default", "delete", "do", "else", "enum", "export", "extends",
                        "false", "finally", "for", "from", "function", "get", "if", "implements",
                        "import", "in", "infer", "instanceof", "interface", "is", "keyof", "let",
                        "module", "namespace", "never", "new", "null", "number", "object", "of",
                        "private", "protected", "public", "readonly", "return", "satisfies", "set",
                        "static", "string", "super", "switch", "symbol", "this", "throw", "true",
                        "try", "type", "typeof", "undefined", "unknown", "var", "void", "while",
                        "with", "yield")
                .types(
                        "Array", "Boolean", "Date", "Error", "Function", "JSON", "Map", "Math",
                        "Number", "Object", "Promise", "ReadonlyArray", "ReadonlyMap", "Record",
                        "RegExp", "Set", "String", "Symbol", "Partial", "Required", "Pick", "Omit")
                .capitalizedTypes(true)
                .dollarIdentifiers(true)
                .build();
    }

    private static SyntaxDefinition pythonDefinition() {
        return code(BDTextFileType.PYTHON)
                .lineComments("#")
                .quotes(tripleDq(), tripleSq(), dq(true, false), sq(true, false))
                .annotationPrefix('@')
                .keywords(
                        "and", "as", "assert", "async", "await", "break", "case", "class",
                        "continue", "def", "del", "elif", "else", "except", "False", "finally",
                        "for", "from", "global", "if", "import", "in", "is", "lambda", "match",
                        "None", "nonlocal", "not", "or", "pass", "raise", "return", "True", "try",
                        "while", "with", "yield", "self", "cls")
                .types(
                        "bool", "bytes", "complex", "dict", "float", "frozenset", "int", "list",
                        "object", "set", "str", "tuple", "type", "BaseException", "Exception",
                        "ValueError", "TypeError", "KeyError", "IndexError", "RuntimeError",
                        "AttributeError", "ImportError", "OSError", "StopIteration")
                .build();
    }

    private static SyntaxDefinition sqlDefinition() {
        return code(BDTextFileType.SQL)
                .lineComments("--")
                .blockComment("/*", "*/")
                .quotes(sq(false, false), dq(false, false), backtick(false))
                .keywords(
                        "add", "all", "alter", "and", "any", "as", "asc", "begin", "between",
                        "by", "cascade", "case", "check", "column", "commit", "constraint",
                        "create", "cross", "database", "default", "delete", "desc", "distinct",
                        "drop", "else", "end", "exists", "false", "foreign", "from", "full",
                        "function", "grant", "group", "having", "if", "in", "index", "inner",
                        "insert", "into", "is", "join", "key", "left", "like", "limit", "not",
                        "null", "offset", "on", "or", "order", "outer", "over", "partition",
                        "primary", "procedure", "references", "returning", "revoke", "right",
                        "rollback", "schema", "select", "set", "table", "then", "transaction",
                        "trigger", "true", "union", "unique", "update", "use", "using", "values",
                        "view", "when", "where", "window", "with")
                .types(
                        "bigint", "bigserial", "binary", "blob", "bool", "boolean", "char",
                        "clob", "date", "datetime", "decimal", "double", "float", "int",
                        "integer", "json", "jsonb", "money", "numeric", "nvarchar", "real",
                        "serial", "smallint", "text", "time", "timestamp", "tinyint", "uuid",
                        "varbinary", "varchar", "xml")
                .caseInsensitiveKeywords(true)
                .build();
    }

    private static SyntaxDefinition markdownDefinition() {
        return SyntaxDefinition.builder(BDTextFileType.MARKDOWN)
                .structure(SyntaxDefinition.Structure.MARKDOWN)
                .build();
    }

    private static SyntaxDefinition yamlDefinition() {
        return SyntaxDefinition.builder(BDTextFileType.YAML)
                .structure(SyntaxDefinition.Structure.YAML)
                .lineComments("#")
                .quotes(dq(true, false), sq(true, false))
                .keywords("true", "false", "yes", "no", "on", "off", "null")
                .caseInsensitiveKeywords(true)
                .build();
    }

    private static SyntaxDefinition propertiesDefinition() {
        return SyntaxDefinition.builder(BDTextFileType.PROPERTIES)
                .structure(SyntaxDefinition.Structure.PROPERTIES)
                .lineComments("#", "!")
                .quotes(dq(true, false), sq(true, false))
                .variableStyle(SyntaxDefinition.VariableStyle.DOLLAR)
                .backslashContinuation(true)
                .build();
    }

    private static SyntaxDefinition csvDefinition() {
        return SyntaxDefinition.builder(BDTextFileType.CSV)
                .structure(SyntaxDefinition.Structure.CSV)
                .csvDelimiter(',')
                .build();
    }

    private static SyntaxDefinition shellDefinition() {
        return code(BDTextFileType.SHELL)
                .lineComments("#")
                .quotes(dq(true, true), sq(false, true), backtick(true))
                .variableStyle(SyntaxDefinition.VariableStyle.DOLLAR)
                .keywords(
                        "if", "then", "else", "elif", "fi", "for", "while", "until", "do", "done",
                        "case", "esac", "in", "function", "select", "time", "return", "exit",
                        "break", "continue", "local", "export", "readonly", "declare", "typeset",
                        "unset", "shift", "source", "alias", "eval", "exec", "trap", "set",
                        "coproc", "true", "false")
                .types(
                        "cd", "echo", "printf", "read", "test", "pwd", "wait", "kill", "jobs",
                        "bg", "fg", "type", "hash", "umask", "let", "getopts", "command", "builtin")
                .build();
    }

    private static SyntaxDefinition cDefinition() {
        return code(BDTextFileType.C)
                .lineComments("//")
                .blockComment("/*", "*/")
                .quotes(dq(true, false), sq(true, false))
                .preprocessorDirectives(true)
                .keywords(
                        "auto", "break", "case", "char", "const", "continue", "default", "do",
                        "double", "else", "enum", "extern", "float", "for", "goto", "if",
                        "inline", "int", "long", "register", "restrict", "return", "short",
                        "signed", "sizeof", "static", "struct", "switch", "typedef", "union",
                        "unsigned", "void", "volatile", "while", "true", "false", "NULL",
                        "_Bool", "_Complex", "_Imaginary", "bool")
                .types(
                        "size_t", "ssize_t", "ptrdiff_t", "int8_t", "int16_t", "int32_t",
                        "int64_t", "uint8_t", "uint16_t", "uint32_t", "uint64_t", "intptr_t",
                        "uintptr_t", "FILE", "va_list", "time_t", "off_t", "pid_t")
                .build();
    }

    private static SyntaxDefinition cppDefinition() {
        return code(BDTextFileType.CPP)
                .lineComments("//")
                .blockComment("/*", "*/")
                .quotes(dq(true, false), sq(true, false))
                .preprocessorDirectives(true)
                .keywords(
                        "alignas", "alignof", "and", "and_eq", "asm", "auto", "bitand", "bitor",
                        "bool", "break", "case", "catch", "char", "char8_t", "char16_t",
                        "char32_t", "class", "co_await", "co_return", "co_yield", "compl",
                        "concept", "const", "consteval", "constexpr", "constinit", "const_cast",
                        "continue", "decltype", "default", "delete", "do", "double",
                        "dynamic_cast", "else", "enum", "explicit", "export", "extern", "false",
                        "final", "float", "for", "friend", "goto", "if", "inline", "int", "long",
                        "mutable", "namespace", "new", "noexcept", "not", "not_eq", "nullptr",
                        "operator", "or", "or_eq", "override", "private", "protected", "public",
                        "register", "reinterpret_cast", "requires", "return", "short", "signed",
                        "sizeof", "static", "static_assert", "static_cast", "struct", "switch",
                        "template", "this", "thread_local", "throw", "true", "try", "typedef",
                        "typeid", "typename", "union", "unsigned", "using", "virtual", "void",
                        "volatile", "wchar_t", "while", "xor", "xor_eq", "NULL")
                .types(
                        "string", "wstring", "vector", "map", "unordered_map", "set",
                        "unordered_set", "pair", "tuple", "array", "deque", "list", "queue",
                        "stack", "optional", "variant", "shared_ptr", "unique_ptr", "weak_ptr",
                        "size_t", "ptrdiff_t", "int8_t", "int16_t", "int32_t", "int64_t",
                        "uint8_t", "uint16_t", "uint32_t", "uint64_t", "ostream", "istream",
                        "stringstream")
                .capitalizedTypes(true)
                .build();
    }

    private static SyntaxDefinition csharpDefinition() {
        return code(BDTextFileType.CSHARP)
                .lineComments("//")
                .blockComment("/*", "*/")
                .quotes(dq(true, false), sq(true, false))
                .preprocessorDirectives(true)
                .keywords(
                        "abstract", "as", "async", "await", "base", "bool", "break", "byte",
                        "case", "catch", "char", "checked", "class", "const", "continue",
                        "decimal", "default", "delegate", "do", "double", "else", "enum", "event",
                        "explicit", "extern", "false", "finally", "fixed", "float", "for",
                        "foreach", "goto", "if", "implicit", "in", "int", "interface", "internal",
                        "is", "lock", "long", "namespace", "new", "null", "object", "operator",
                        "out", "override", "params", "private", "protected", "public", "readonly",
                        "record", "ref", "return", "sbyte", "sealed", "short", "sizeof",
                        "stackalloc", "static", "string", "struct", "switch", "this", "throw",
                        "true", "try", "typeof", "uint", "ulong", "unchecked", "unsafe",
                        "ushort", "using", "var", "virtual", "void", "volatile", "while", "yield")
                .types(
                        "String", "Int32", "Int64", "UInt32", "UInt64", "Object", "Boolean",
                        "Double", "Decimal", "Byte", "Char", "List", "Dictionary", "HashSet",
                        "IEnumerable", "IList", "Task", "Exception", "Console", "Math", "Guid",
                        "DateTime", "TimeSpan", "Span", "Memory")
                .capitalizedTypes(true)
                .build();
    }

    private static SyntaxDefinition goDefinition() {
        return code(BDTextFileType.GO)
                .lineComments("//")
                .blockComment("/*", "*/")
                .quotes(dq(true, false), backtick(false), sq(true, false))
                .keywords(
                        "break", "case", "chan", "const", "continue", "default", "defer", "else",
                        "fallthrough", "for", "func", "go", "goto", "if", "import", "interface",
                        "map", "package", "range", "return", "select", "struct", "switch", "type",
                        "var", "nil", "true", "false", "iota")
                .types(
                        "any", "bool", "byte", "comparable", "complex64", "complex128", "error",
                        "float32", "float64", "int", "int8", "int16", "int32", "int64", "rune",
                        "string", "uint", "uint8", "uint16", "uint32", "uint64", "uintptr")
                .build();
    }

    private static SyntaxDefinition rustDefinition() {
        return code(BDTextFileType.RUST)
                .lineComments("//")
                .blockComment("/*", "*/")
                .quotes(dq(true, true))
                .keywords(
                        "as", "async", "await", "break", "const", "continue", "crate", "dyn",
                        "else", "enum", "extern", "false", "fn", "for", "if", "impl", "in",
                        "let", "loop", "match", "mod", "move", "mut", "pub", "ref", "return",
                        "self", "Self", "static", "struct", "super", "trait", "true", "try",
                        "type", "union", "unsafe", "use", "where", "while", "yield")
                .types(
                        "i8", "i16", "i32", "i64", "i128", "isize", "u8", "u16", "u32", "u64",
                        "u128", "usize", "f32", "f64", "bool", "char", "str", "String", "Option",
                        "Result", "Vec", "Box", "Rc", "Arc", "HashMap", "HashSet", "VecDeque",
                        "Iterator", "Some", "None", "Ok", "Err")
                .capitalizedTypes(true)
                .build();
    }

    private static SyntaxDefinition kotlinDefinition() {
        return code(BDTextFileType.KOTLIN)
                .lineComments("//")
                .blockComment("/*", "*/")
                .quotes(tripleDq(), dq(true, false), sq(true, false))
                .annotationPrefix('@')
                .keywords(
                        "abstract", "actual", "annotation", "as", "break", "by", "catch", "class",
                        "companion", "const", "constructor", "continue", "crossinline", "data",
                        "delegate", "do", "dynamic", "else", "enum", "expect", "external",
                        "false", "field", "file", "final", "finally", "for", "fun", "get", "if",
                        "import", "in", "infix", "init", "inline", "inner", "interface",
                        "internal", "is", "lateinit", "noinline", "null", "object", "open",
                        "operator", "out", "override", "package", "param", "private",
                        "property", "protected", "public", "receiver", "reified", "return",
                        "sealed", "set", "setparam", "super", "suspend", "tailrec", "this",
                        "throw", "true", "try", "typealias", "typeof", "val", "var", "vararg",
                        "when", "where", "while")
                .types(
                        "Any", "Unit", "Nothing", "Boolean", "Byte", "Char", "Double", "Float",
                        "Int", "Long", "Short", "String", "Array", "List", "MutableList", "Map",
                        "MutableMap", "Set", "MutableSet", "Pair", "Triple", "Sequence",
                        "Iterable", "IntArray", "LongArray", "ByteArray")
                .capitalizedTypes(true)
                .build();
    }

    private static SyntaxDefinition phpDefinition() {
        return code(BDTextFileType.PHP)
                .lineComments("//", "#")
                .blockComment("/*", "*/")
                .quotes(dq(true, true), sq(true, true))
                .variableStyle(SyntaxDefinition.VariableStyle.DOLLAR)
                .keywords(
                        "abstract", "and", "array", "as", "break", "callable", "case", "catch",
                        "class", "clone", "const", "continue", "declare", "default", "do",
                        "echo", "else", "elseif", "empty", "enddeclare", "endfor", "endforeach",
                        "endif", "endswitch", "endwhile", "enum", "eval", "exit", "extends",
                        "final", "finally", "fn", "for", "foreach", "function", "global", "goto",
                        "if", "implements", "include", "include_once", "instanceof", "insteadof",
                        "interface", "isset", "list", "match", "namespace", "new", "or", "print",
                        "private", "protected", "public", "readonly", "require", "require_once",
                        "return", "static", "switch", "throw", "trait", "try", "unset", "use",
                        "var", "while", "xor", "yield", "true", "false", "null")
                .types(
                        "int", "float", "string", "bool", "array", "object", "mixed", "void",
                        "never", "iterable", "callable", "self", "parent", "static", "Exception",
                        "Throwable", "Error", "Closure", "Generator", "ArrayAccess")
                .capitalizedTypes(true)
                .build();
    }

    private static SyntaxDefinition rubyDefinition() {
        return code(BDTextFileType.RUBY)
                .lineComments("#")
                .quotes(dq(true, true), sq(true, true), backtick(true))
                .annotationPrefix('@')
                .variableStyle(SyntaxDefinition.VariableStyle.DOLLAR)
                .keywords(
                        "BEGIN", "END", "alias", "and", "begin", "break", "case", "class", "def",
                        "do", "else", "elsif", "end", "ensure", "false", "for", "if", "in",
                        "module", "next", "nil", "not", "or", "redo", "rescue", "retry",
                        "return", "self", "super", "then", "true", "undef", "unless", "until",
                        "when", "while", "yield", "require", "require_relative", "attr_accessor",
                        "attr_reader", "attr_writer", "include", "extend", "prepend", "private",
                        "protected", "public", "raise", "lambda", "proc")
                .types(
                        "Array", "Hash", "String", "Symbol", "Integer", "Float", "Numeric",
                        "Object", "Class", "Module", "Range", "Regexp", "Proc", "Time", "File",
                        "IO", "Exception", "StandardError", "Enumerable", "Struct", "Thread")
                .capitalizedTypes(true)
                .build();
    }

    private static SyntaxDefinition luaDefinition() {
        return code(BDTextFileType.LUA)
                .lineComments("--")
                .blockComment("--[[", "]]")
                .quotes(dq(true, false), sq(true, false),
                        new SyntaxDefinition.Quote("[[", "]]", false, true))
                .keywords(
                        "and", "break", "do", "else", "elseif", "end", "false", "for", "function",
                        "goto", "if", "in", "local", "nil", "not", "or", "repeat", "return",
                        "then", "true", "until", "while")
                .types(
                        "assert", "collectgarbage", "dofile", "error", "getmetatable", "ipairs",
                        "load", "loadfile", "next", "pairs", "pcall", "print", "rawequal",
                        "rawget", "rawset", "require", "select", "setmetatable", "tonumber",
                        "tostring", "type", "xpcall", "coroutine", "string", "table", "math",
                        "io", "os", "debug", "utf8")
                .build();
    }

    private static SyntaxDefinition tomlDefinition() {
        return SyntaxDefinition.builder(BDTextFileType.TOML)
                .structure(SyntaxDefinition.Structure.PROPERTIES)
                .lineComments("#")
                .quotes(tripleDq(), tripleSq(), dq(true, false), sq(false, false))
                .keywords("true", "false")
                .iniSections(true)
                .build();
    }

    private static SyntaxDefinition iniDefinition() {
        return SyntaxDefinition.builder(BDTextFileType.INI)
                .structure(SyntaxDefinition.Structure.PROPERTIES)
                .lineComments("#", ";")
                .quotes(dq(true, false), sq(true, false))
                .iniSections(true)
                .build();
    }

    private static SyntaxDefinition batchDefinition() {
        return code(BDTextFileType.BATCH)
                .lineComments("::")
                .lineCommentWords("REM")
                .quotes(dq(false, false))
                .variableStyle(SyntaxDefinition.VariableStyle.PERCENT)
                .keywords(
                        "if", "else", "for", "in", "do", "goto", "call", "exit", "set",
                        "setlocal", "endlocal", "shift", "echo", "rem", "pause", "cd", "pushd",
                        "popd", "dir", "del", "erase", "copy", "move", "ren", "rename", "md",
                        "mkdir", "rd", "rmdir", "start", "title", "color", "cls", "type", "find",
                        "findstr", "sort", "more", "timeout", "choice", "ver", "vol", "path",
                        "prompt", "break", "assoc", "ftype", "reg", "sc", "net", "tasklist",
                        "taskkill", "not", "exist", "defined", "errorlevel")
                .caseInsensitiveKeywords(true)
                .build();
    }

    private static SyntaxDefinition logDefinition() {
        return SyntaxDefinition.builder(BDTextFileType.LOG)
                .structure(SyntaxDefinition.Structure.LOG)
                .quotes(dq(true, false), sq(true, false))
                .keywords(
                        "trace", "debug", "info", "warn", "warning", "error", "fatal", "severe",
                        "fine", "finer", "finest", "notice", "critical", "panic")
                .caseInsensitiveKeywords(true)
                .build();
    }

    private static SyntaxDefinition diffDefinition() {
        return SyntaxDefinition.builder(BDTextFileType.DIFF)
                .structure(SyntaxDefinition.Structure.DIFF)
                .build();
    }

    static {
        // 防御性检查：所有枚举值都必须有定义。
        for (BDTextFileType fileType : BDTextFileType.values()) {
            Objects.requireNonNull(DEFINITIONS.get(fileType), () -> "missing syntax definition for " + fileType);
        }
        if (DEFINITIONS.size() != BDTextFileType.values().length) {
            throw new IllegalStateException("syntax definition count mismatch: " + DEFINITIONS.size());
        }
    }
}
