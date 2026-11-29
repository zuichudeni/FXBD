import com.xx.UI.complex.textArea.view.dataFormat.analyse.BDToken;
import com.xx.UI.complex.textArea.view.dataFormat.analyse.BDTokenEntryList;
import com.xx.UI.complex.textArea.view.dataFormat.example.java.BDAnalyseJava;
import com.xx.UI.complex.textArea.view.dataFormat.example.java.JavaImp.BlockEnumJava;
import com.xx.UI.complex.textArea.view.dataFormat.filetype.BDTextFileType;
import com.xx.UI.complex.textArea.view.dataFormat.filetype.common.BDCommonTextAnalyse;
import com.xx.UI.complex.textArea.view.dataFormat.filetype.common.SyntaxDefinitions;

import java.util.List;
import java.util.Map;

public class AnalysisPerf {
    public static void main(String[] args) {
        StringBuilder java = new StringBuilder("package demo;\n\npublic class Big {\n");
        for (int i = 0; i < 5000; i++) {
            java.append("    // line ").append(i).append("\n");
            java.append("    private String field").append(i).append(" = \"value ").append(i)
                    .append("\"; // comment\n");
            java.append("    public int method").append(i).append("(int a) { return a + ")
                    .append(i).append("; }\n");
        }
        java.append("}\n");
        String text = java.toString();
        long t0 = System.nanoTime();
        BDAnalyseJava analyse = new BDAnalyseJava();
        List<BDToken<BlockEnumJava>> tokens = analyse.getBDToken(text);
        long t1 = System.nanoTime();
        Map<Integer, BDTokenEntryList<BlockEnumJava>> entries = analyse.transformTokenEntry(text);
        long t2 = System.nanoTime();
        System.out.printf("java: chars=%d lines=%d tokens=%d getBDToken=%.1fms transformTokenEntry=%.1fms%n",
                text.length(), text.lines().count(), tokens.size(), (t1 - t0) / 1e6, (t2 - t1) / 1e6);

        String js = "const x = 1; // comment\n".repeat(5000);
        BDCommonTextAnalyse common = new BDCommonTextAnalyse(SyntaxDefinitions.of(BDTextFileType.JAVASCRIPT));
        long t3 = System.nanoTime();
        List<BDToken<com.xx.UI.complex.textArea.view.dataFormat.filetype.common.CommonTokenType>> jsTokens =
                common.getBDToken(js);
        long t4 = System.nanoTime();
        Map<Integer, BDTokenEntryList<com.xx.UI.complex.textArea.view.dataFormat.filetype.common.CommonTokenType>> jsEntries =
                common.transformTokenEntry(js);
        long t5 = System.nanoTime();
        System.out.printf("js: chars=%d tokens=%d getBDToken=%.1fms transformTokenEntry=%.1fms%n",
                js.length(), jsTokens.size(), (t4 - t3) / 1e6, (t5 - t4) / 1e6);

        System.out.println("java entries=" + entries.size() + " js entries=" + jsEntries.size());
    }
}
