/*
 * Copyright (C) 2020 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.example.android.pictureinpicture.widget;

import android.content.Context;
import android.graphics.SurfaceTexture;
import android.media.MediaFormat;
import android.opengl.EGL14;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.os.Handler;
import android.util.AttributeSet;
import android.view.Surface;

import androidx.annotation.Nullable;

import java.util.concurrent.atomic.AtomicBoolean;

import javax.microedition.khronos.egl.EGL10;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.egl.EGLContext;
import javax.microedition.khronos.egl.EGLDisplay;
import javax.microedition.khronos.egl.EGLSurface;
import javax.microedition.khronos.opengles.GL10;

// From ExoPlayer/demos/gl/src/main/java/com/google/android/exoplayer2/gldemo/VideoProcessingGLSurfaceView

/**
 * {@link GLSurfaceView} that creates a GL context (optionally for protected content) and passes
 *
 * <p>This view must be created programmatically, as it is necessary to specify whether a context
 * supporting protected content should be created at construction time.
 */
public final class VideoProcessingGLSurfaceView extends GLSurfaceView {

    private static final int EGL_PROTECTED_CONTENT_EXT = 0x32C0;

    private final Handler mainHandler;

    /**
     * Creates a new instance. Pass {@code true} for {@code requireSecureContext} if the {@link
     * GLSurfaceView GLSurfaceView's} associated GL context should handle secure content (if the
     * device supports it).
     *
     * @param context              The {@link Context}.
     * @param requireSecureContext Whether a GL context supporting protected content should be
     *                             created, if supported by the device.
     */
    @SuppressWarnings("InlinedApi")
    public VideoProcessingGLSurfaceView(
            Context context, boolean requireSecureContext, AttributeSet attrs) {
        super(context, attrs);
        mainHandler = new Handler();
        setEGLContextClientVersion(2);
        setEGLConfigChooser(
                /* redSize= */ 8,
                /* greenSize= */ 8,
                /* blueSize= */ 8,
                /* alphaSize= */ 8,
                /* depthSize= */ 0,
                /* stencilSize= */ 0);


        setEGLContextFactory(
                new EGLContextFactory() {
                    @Override
                    public EGLContext createContext(EGL10 egl, EGLDisplay display, EGLConfig eglConfig) {
                        int[] glAttributes;
                        if (requireSecureContext) {
                            glAttributes =
                                    new int[]{
                                            EGL14.EGL_CONTEXT_CLIENT_VERSION,
                                            2,
                                            EGL_PROTECTED_CONTENT_EXT,
                                            EGL14.EGL_TRUE,
                                            EGL14.EGL_NONE
                                    };
                        } else {
                            glAttributes = new int[]{EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE};
                        }
                        return egl.eglCreateContext(
                                display, eglConfig,  EGL10.EGL_NO_CONTEXT, glAttributes);
                    }

                    @Override
                    public void destroyContext(EGL10 egl, EGLDisplay display, EGLContext context) {
                        egl.eglDestroyContext(display, context);
                    }
                });



        setEGLWindowSurfaceFactory(
                new EGLWindowSurfaceFactory() {
                    @Override
                    public EGLSurface createWindowSurface(
                            EGL10 egl, EGLDisplay display, EGLConfig config, Object nativeWindow) {
                        int[] attribsList =
                                requireSecureContext
                                        ? new int[]{EGL_PROTECTED_CONTENT_EXT, EGL14.EGL_TRUE, EGL10.EGL_NONE}
                                        : new int[]{EGL10.EGL_NONE};
                        return egl.eglCreateWindowSurface(display, config, nativeWindow, attribsList);
                    }

                    @Override
                    public void destroySurface(EGL10 egl, EGLDisplay display, EGLSurface surface) {
                        egl.eglDestroySurface(display, surface);
                    }
                });

    }

  @Override
  public void setRenderer(Renderer renderer) {
    super.setRenderer(renderer);

    //setRenderMode(GLSurfaceView.RENDERMODE_WHEN_DIRTY);
    setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
  }

  @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
    }


}
