package com.xx.UI.complex.textArea.view.dataFormat.filetype;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 无 JUnit Platform Console 环境下的自检入口。
 *
 * <p>本机会把测试源码中的 JUnit 5 {@code @Test} 方法反射执行一遍，从而在不依赖
 * junit-platform-launcher/console 的情况下验证核心用例。测试本身仍然保留为
 * 标准 JUnit 5 测试，可直接交给 Maven/Gradle 运行。</p>
 *
 * <p>运行方式：</p>
 * <pre>
 * java -cp &lt;deps&gt;;target\baseline-classes;target\ext-classes;target\ext-test-classes \
 *      com.xx.UI.complex.textArea.view.dataFormat.filetype.HighlightSelfCheck
 * </pre>
 */
public final class HighlightSelfCheck {

    private static final String[] TEST_CLASS_NAMES = {
            "com.xx.UI.complex.textArea.view.dataFormat.filetype.BDTextFileTypesTest",
            "com.xx.UI.complex.textArea.view.dataFormat.filetype.common.BDCommonTextAnalyseTest"
    };

    private HighlightSelfCheck() {
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== BD text file type / common syntax highlight self-check ===");
        System.out.printf("[INFO] file types=%d, supported extensions=%d, syntax definitions=%d%n",
                BDTextFileTypes.all().size(),
                BDTextFileTypes.supportedExtensions().size(),
                BDTextFileType.values().length);

        int passed = 0;
        int failed = 0;
        for (String className : TEST_CLASS_NAMES) {
            Class<?> testClass = Class.forName(className);
            List<Method> tests = new ArrayList<>();
            for (Method method : testClass.getDeclaredMethods()) {
                if (method.isAnnotationPresent(Test.class)) {
                    tests.add(method);
                }
            }
            if (tests.isEmpty()) {
                throw new IllegalStateException("no @Test methods found in " + className);
            }
            tests.sort(Comparator.comparing(Method::getName));
            Constructor<?> constructor = testClass.getDeclaredConstructor();
            constructor.setAccessible(true);
            for (Method test : tests) {
                test.setAccessible(true);
                Object instance = constructor.newInstance();
                try {
                    test.invoke(instance);
                    passed++;
                    System.out.println("[PASS] " + testClass.getSimpleName() + "#" + test.getName());
                } catch (InvocationTargetException e) {
                    failed++;
                    System.out.println("[FAIL] " + testClass.getSimpleName() + "#" + test.getName());
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    cause.printStackTrace(System.out);
                }
            }
        }

        System.out.printf("%nSelf-check result: %d passed, %d failed%n", passed, failed);
        if (failed > 0 || passed == 0) {
            System.exit(1);
        }
    }
}
