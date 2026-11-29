import com.xx.UI.complex.textArea.view.dataFormat.analyse.BDToken;
import com.xx.UI.complex.textArea.view.dataFormat.filetype.BDTextFileType;
import com.xx.UI.complex.textArea.view.dataFormat.filetype.common.BDCommonTextAnalyse;
import com.xx.UI.complex.textArea.view.dataFormat.filetype.common.CommonTokenType;

import java.util.List;

public class TokenDump {
    public static void main(String[] args) {
        dump(BDTextFileType.JAVA, "public class A { // hi\n  String s = \"x\"; /* b\n c */ int n = 42; }");
        dump(BDTextFileType.PYTHON, "def f(x):\n    # c\n    s = \"\"\"a\nb\"\"\"\n    return True");
        dump(BDTextFileType.XML, "<root id=\"1\"><child>text</child><!-- c --></root>");
        dump(BDTextFileType.MARKDOWN, "# T\n\n- a\n\n```java\nint x = 1;\n```\n\n[l](https://e.com)");
        dump(BDTextFileType.YAML, "name: demo\nitems:\n  - one\n# c\nflag: true");
        dump(BDTextFileType.CSV, "a,b\n\"x,y\",2");
        dump(BDTextFileType.SHELL, "#!/bin/sh\nNAME=\"w\"\necho $NAME # c");
        dump(BDTextFileType.DIFF, "--- a\n+++ b\n@@ -1 +1 @@\n-old\n+new");
    }

    private static void dump(BDTextFileType type, String text) {
        System.out.println("=== " + type + " ===");
        List<BDToken<CommonTokenType>> tokens = new BDCommonTextAnalyse(type).getBDToken(text);
        String[] lines = text.split("\n", -1);
        for (BDToken<CommonTokenType> token : tokens) {
            String line = lines[token.getParagraphIndex()];
            for (BDToken.Range<CommonTokenType> range : token.getRanges()) {
                System.out.printf("  p%d [%d,%d) %-14s |%s|%n",
                        token.getParagraphIndex(), range.start(), range.end(), range.type(),
                        line.substring(range.start(), range.end()));
            }
        }
    }
}
