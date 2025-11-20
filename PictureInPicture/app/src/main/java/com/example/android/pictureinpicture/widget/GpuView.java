package com.example.android.pictureinpicture.widget;


import android.content.Context;
import android.graphics.Color;
import android.opengl.GLSurfaceView;
import android.os.Handler;
import android.os.Message;
import android.transition.TransitionManager;
import android.util.AttributeSet;

import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.example.android.apis.graphics.CubeRenderer;
import com.example.android.pictureinpicture.R;


public class GpuView extends RelativeLayout {
    private static final int MSG_UPDATE_FPS = 1;
    /**
     * Shows the video playback.
     */
    private final GLSurfaceView mSurfaceView;

    // Controls
    private final ImageButton mToggle;

    private final TextView mFps;
    private final View mShade;
    private final ImageButton mFastForward;
    private final ImageButton mFastRewind;
    private final ImageButton mMinimize;

    private boolean mAdjustViewBounds;

    private final CubeRenderer mCubeRenderer;
    private final RendererThreeShaderTest mRendererThreeShaderTest;

    private Handler mHandler = new Handler() {

        @Override
        public void handleMessage(Message msg) {
            switch (msg.arg1) {
                case MSG_UPDATE_FPS:
                    String text = String.format("%d FPS", mCubeRenderer.getAndResetFrames());
                    mFps.setText(text);

                    refreshFps();
                    break;
            }
        }

    };

    boolean mIsSecure = true;

    private void refreshFps() {
        Message refreshMsg = Message.obtain();
        refreshMsg.arg1 = MSG_UPDATE_FPS;
        mHandler.removeMessages(MSG_UPDATE_FPS);
        mHandler.sendMessageDelayed( refreshMsg, 1000);
    }

    public GpuView(Context context) {
        this(context, null);
    }

    public GpuView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public GpuView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context);

        setBackgroundColor(Color.BLACK);

        // Inflate the content
        inflate(context, R.layout.view_gpu, this);
        FrameLayout surface = findViewById(R.id.surface);

        mCubeRenderer = new CubeRenderer(false);
        mRendererThreeShaderTest = new RendererThreeShaderTest();

        if(false) {
            mSurfaceView = new VideoProcessingGLSurfaceView(context, mIsSecure, attrs);
            mSurfaceView.setRenderer(mRendererThreeShaderTest);
        } else {
            mSurfaceView = new GLSurfaceView(context, attrs);
            mSurfaceView.setRenderer(mCubeRenderer);
        }

        surface.addView(mSurfaceView);

        mShade = findViewById(R.id.shade);
        mToggle = findViewById(R.id.toggle);
        mFastForward = findViewById(R.id.fast_forward);
        mFastRewind = findViewById(R.id.fast_rewind);
        mMinimize = findViewById(R.id.minimize);

        this.setId(R.id.gpu);
        mFps = findViewById(R.id.fps);

        refreshFps();
    }

    /**
     * Shows all the controls.
     */
    public void showControls() {
        TransitionManager.beginDelayedTransition(this);
        mShade.setVisibility(View.VISIBLE);
        mToggle.setVisibility(View.VISIBLE);
        mFastForward.setVisibility(View.VISIBLE);
        mFastRewind.setVisibility(View.VISIBLE);
        mMinimize.setVisibility(View.VISIBLE);
    }

    /**
     * Hides all the controls.
     */
    public void hideControls() {
        TransitionManager.beginDelayedTransition(this);
        mShade.setVisibility(View.INVISIBLE);
        mToggle.setVisibility(View.INVISIBLE);
        mFastForward.setVisibility(View.INVISIBLE);
        mFastRewind.setVisibility(View.INVISIBLE);
        mMinimize.setVisibility(View.INVISIBLE);
    }

    public boolean isPlaying() {
        return true;
    }

    public void setAdjustViewBounds(boolean adjustViewBounds) {
        if (mAdjustViewBounds == adjustViewBounds) {
            return;
        }
        mAdjustViewBounds = adjustViewBounds;
        if (adjustViewBounds) {
            setBackground(null);
        } else {
            setBackgroundColor(Color.BLACK);
        }
        requestLayout();
    }

    public void play() {

    }

    public void pause() {

    }


    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (mSurfaceView != null) {
            final int videoWidth = 500;
            final int videoHeight = 500;
            if (videoWidth != 0 && videoHeight != 0) {
                final int width = MeasureSpec.getSize(widthMeasureSpec);
                final int widthMode = MeasureSpec.getMode(widthMeasureSpec);
                final int height = MeasureSpec.getSize(heightMeasureSpec);
                final int heightMode = MeasureSpec.getMode(heightMeasureSpec);
                final float aspectRatio = (float) videoHeight / videoWidth;

                if (mAdjustViewBounds) {
                    if (widthMode == MeasureSpec.EXACTLY && heightMode != MeasureSpec.EXACTLY) {
                        super.onMeasure(
                                widthMeasureSpec,
                                MeasureSpec.makeMeasureSpec(
                                        (int) (width * aspectRatio), MeasureSpec.EXACTLY));
                    } else if (widthMode != MeasureSpec.EXACTLY
                            && heightMode == MeasureSpec.EXACTLY) {
                        super.onMeasure(
                                MeasureSpec.makeMeasureSpec(
                                        (int) (height / aspectRatio), MeasureSpec.EXACTLY),
                                heightMeasureSpec);
                    } else {
                        // all exactly
                        super.onMeasure(
                                widthMeasureSpec,
                                MeasureSpec.makeMeasureSpec(
                                        (int) (width * aspectRatio), MeasureSpec.EXACTLY));
                    }
                } else {
                    int newWidth = width;
                    int newHeight = height - 300;

                    if (newHeight > newWidth) {
                        newHeight = newHeight;
                    }

                    super.onMeasure(MeasureSpec.makeMeasureSpec(newWidth, MeasureSpec.EXACTLY),
                            MeasureSpec.makeMeasureSpec(newHeight, MeasureSpec.EXACTLY));
                }
                return;
            }
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

}
