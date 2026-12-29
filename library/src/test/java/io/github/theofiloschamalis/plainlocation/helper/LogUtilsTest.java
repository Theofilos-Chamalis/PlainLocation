// Modified for Plain Location by Theofilos Chamalis. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.helper;

import io.github.theofiloschamalis.plainlocation.helper.logging.Logger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.times;

public class LogUtilsTest {

    @Mock
    private Logger mockLogger;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        LogUtils.setLogger(mockLogger);
    }

    @Test
    public void whenLoggingIsDisabledItShouldNotForwardToLogger() {
        LogUtils.enable(false);

        LogUtils.logD("Dmessage");
        LogUtils.logE("Emessage");
        LogUtils.logI("Imessage");
        LogUtils.logV("Vmessage");
        LogUtils.logW("Wmessage");

        verifyNoInteractions(mockLogger);
    }

    @Test
    public void whenLoggingIsEnabledItShouldForwardToLogger() {
        LogUtils.enable(true);

        LogUtils.logD("Dmessage");
        LogUtils.logE("Emessage");
        LogUtils.logI("Imessage");
        LogUtils.logV("Vmessage");
        LogUtils.logW("Wmessage");

        verify(mockLogger, times(1)).logD(eq("PlainLocation"), eq("Dmessage"));
        verify(mockLogger, times(1)).logE(eq("PlainLocation"), eq("Emessage"));
        verify(mockLogger, times(1)).logI(eq("PlainLocation"), eq("Imessage"));
        verify(mockLogger, times(1)).logV(eq("PlainLocation"), eq("Vmessage"));
        verify(mockLogger, times(1)).logW(eq("PlainLocation"), eq("Wmessage"));
    }

    @Test
    public void whenChangingLoggerItShouldLogIntoIt() {
        LogUtils.enable(true);

        Logger newLogger = mock(Logger.class);
        LogUtils.setLogger(newLogger);
        LogUtils.logD("Dmessage");

        verify(newLogger, times(1)).logD(anyString(), eq("Dmessage"));
        verify(mockLogger, times(0)).logD(anyString(), anyString());
    }
}
