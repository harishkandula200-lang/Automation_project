package com.framework.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * RetryListener — Auto-assigns RetryAnalyzer to ALL TestNG test methods.
 *
 * Without this listener, you'd have to annotate every @Test with:
 *   @Test(retryAnalyzer = RetryAnalyzer.class)
 *
 * With this listener registered in testng.xml, it applies automatically.
 *
 * Registration in testng.xml:
 *   <listeners>
 *     <listener class-name="com.framework.utils.RetryListener"/>
 *   </listeners>
 */
public class RetryListener implements IAnnotationTransformer {

    private static final Logger log = LogManager.getLogger(RetryListener.class);

    @Override
    public void transform(ITestAnnotation annotation,
                          Class testClass,
                          Constructor testConstructor,
                          Method testMethod) {
        // Assign RetryAnalyzer to every test method automatically
        if (annotation.getRetryAnalyzerClass() == null) {
            annotation.setRetryAnalyzer(RetryAnalyzer.class);
            if (testMethod != null) {
                log.debug("RetryAnalyzer assigned to: {}.{}",
                    testMethod.getDeclaringClass().getSimpleName(),
                    testMethod.getName());
            }
        }
    }
}
