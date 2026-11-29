import com.xx.UI.complex.textArea.view.BDTextArea;
import com.xx.UI.complex.textArea.view.dataFormat.analyse.BDTextInitFactory;
import com.xx.UI.complex.textArea.view.dataFormat.filetype.BDTextFileType;
import com.xx.UI.complex.textArea.view.dataFormat.filetype.BDTextFileTypes;
import com.xx.UI.complex.textArea.view.dataFormat.filetype.common.BDCommonTextInitFactory;
import com.xx.UI.complex.textArea.view.dataFormat.filetype.common.SyntaxDefinitions;

import java.nio.file.Path;

public class IntegrationProbe {
    public static void apply(BDTextArea area, Path path) {
        BDTextFileType type = BDTextFileTypes.detect(path);
        BDTextInitFactory<?> factory = type.createTextInitFactory(area);
        area.setTextInitFactory(factory);
        BDCommonTextInitFactory common = new BDCommonTextInitFactory(area, type);
        BDCommonTextInitFactory custom = new BDCommonTextInitFactory(area, SyntaxDefinitions.of(type));
        boolean supported = BDTextFileTypes.isSupported(path);
        System.out.println(type.displayName() + type.extensions().size() + supported
                + common.getDefinition() + custom.getDefinition() + BDTextFileTypes.all().size());
    }
}
