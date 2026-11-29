import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.List;

public class JUnit5MiniRunner {
    public static void main(String[] args) throws Exception {
        int passed = 0;
        int failed = 0;
        for (String className : List.of(
                "com.xx.UI.complex.textArea.content.BDTextAreaContentRegressionTest",
                "com.xx.UI.complex.textArea.view.BracketMatcherTest",
                "com.xx.UI.complex.textArea.view.BDMarkerModelTest")) {
            Class<?> type = Class.forName(className);
            var constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            Object instance = constructor.newInstance();
            for (Method method : type.getDeclaredMethods()) {
                if (method.getAnnotation(Test.class) == null) continue;
                try {
                    method.setAccessible(true);
                    method.invoke(instance);
                    passed++;
                    System.out.println("PASS " + className + "#" + method.getName());
                } catch (Throwable t) {
                    failed++;
                    Throwable cause = t.getCause() == null ? t : t.getCause();
                    System.out.println("FAIL " + className + "#" + method.getName() + " -> " + cause);
                }
            }
        }
        System.out.println("RESULT passed=" + passed + " failed=" + failed);
        if (failed > 0) System.exit(1);
    }
}
