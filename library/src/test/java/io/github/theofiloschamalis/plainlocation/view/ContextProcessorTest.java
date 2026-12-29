// Copyright 2026 Theofilos Chamalis. Licensed under the Apache License 2.0. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.view;

import android.content.Context;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ContextProcessorTest {

    private final Context context = mock(Context.class);

    @Test
    public void anyContextShouldBeReducedToTheApplicationContext() {
        Context application = mock(Context.class);
        when(context.getApplicationContext()).thenReturn(application);

        assertThat(new ContextProcessor(context).getContext()).isSameAs(application);
    }

    @Test
    public void contextShouldBeKeptWhileTheApplicationIsStillBeingCreated() {
        assertThat(new ContextProcessor(context).getContext()).isSameAs(context);
    }

    @Test
    public void missingContextShouldBeRejected() {
        assertThatThrownBy(() -> new ContextProcessor(null)).isInstanceOf(IllegalArgumentException.class);
    }
}
