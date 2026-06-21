package com.example.photosynthesisapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.SurfaceView;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import org.opencv.android.CameraBridgeViewBase;
import org.opencv.android.OpenCVLoader;
import org.opencv.core.Mat;

public class MainActivity extends AppCompatActivity implements CameraBridgeViewBase.CvCameraViewListener2 {

    private static final String TAG = "MainActivity";
    private static final int CAMERA_PERMISSION_REQUEST = 100;
    private CameraBridgeViewBase javaCameraView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Keep the screen on while the kid is scanning leaves
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_main);

        javaCameraView = findViewById(R.id.camera_view);
        javaCameraView.setVisibility(SurfaceView.VISIBLE);
        // Notice: setMaxFrameSize is GONE
        javaCameraView.setCvCameraViewListener(this);

        // Ask for Camera Permissions
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_REQUEST);
        } else {
            // Permission was already granted, tell OpenCV it is safe
            javaCameraView.setCameraPermissionGranted();
        }

        // Find your icons
        ImageView iconSun = findViewById(R.id.icon_sun);
        ImageView iconWater = findViewById(R.id.icon_water);
        ImageView iconCo2 = findViewById(R.id.icon_co2);
        View targetZone = findViewById(R.id.target_leaf_zone);

        // Create the Drag Listener
        View.OnTouchListener dragListener = new View.OnTouchListener() {
            float dX, dY;

            @Override
            public boolean onTouch(View view, android.view.MotionEvent event) {
                switch (event.getAction()) {
                    case android.view.MotionEvent.ACTION_DOWN:
                        // Remember where the user grabbed the icon
                        dX = view.getX() - event.getRawX();
                        dY = view.getY() - event.getRawY();
                        break;

                    case android.view.MotionEvent.ACTION_MOVE:
                        // Move the icon with the finger
                        view.animate()
                                .x(event.getRawX() + dX)
                                .y(event.getRawY() + dY)
                                .setDuration(0)
                                .start();
                        break;

                    case android.view.MotionEvent.ACTION_UP:
                        // 1. Get the absolute physical screen coordinates of the Target Zone
                        int[] targetLocation = new int[2];
                        targetZone.getLocationOnScreen(targetLocation);
                        int targetX = targetLocation[0];
                        int targetY = targetLocation[1];
                        int targetWidth = targetZone.getWidth();
                        int targetHeight = targetZone.getHeight();

                        // 2. Get the absolute physical screen coordinates of the Dragged Icon
                        int[] iconLocation = new int[2];
                        view.getLocationOnScreen(iconLocation);

                        // 3. Calculate the exact dead-center pixel of the dragged icon
                        int iconCenterX = iconLocation[0] + (view.getWidth() / 2);
                        int iconCenterY = iconLocation[1] + (view.getHeight() / 2);

                        // 4. Check if the center pixel is inside the target box
                        if (iconCenterX >= targetX && iconCenterX <= (targetX + targetWidth) &&
                                iconCenterY >= targetY && iconCenterY <= (targetY + targetHeight)) {

                            // BOOM! Perfect collision. Hide the icon.
                            view.setVisibility(View.INVISIBLE);

                            // Flash the giant GOOD JOB text
                            android.widget.TextView successText = findViewById(R.id.success_message);
                            successText.setVisibility(View.VISIBLE);

                            successText.postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    successText.setVisibility(View.INVISIBLE);
                                }
                            }, 1500);

                        }
                        break;
                    default:
                        return false;
                }
                return true;
            }
        };

        // Attach the listener to all three icons
        iconSun.setOnTouchListener(dragListener);
        iconWater.setOnTouchListener(dragListener);
        iconCo2.setOnTouchListener(dragListener);

        Button btnStartQuiz = findViewById(R.id.btn_start_quiz);
        btnStartQuiz.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, QuizActivity.class);
            startActivity(intent);
        });

        // 1. Link the VideoView from XML
        VideoView videoView = findViewById(R.id.educational_video);

        videoView.setZOrderMediaOverlay(true);

        // 2. Build the path to raw folder
        String videoPath = "android.resource://" + getPackageName() + "/" + R.raw.plant_video;

        // 3. Parse the path and set it
        android.net.Uri uri = android.net.Uri.parse(videoPath);
        videoView.setVideoURI(uri);

        // 4. Add the default Android Play/Pause controls
        android.widget.MediaController mediaController = new android.widget.MediaController(this);
        videoView.setMediaController(mediaController);
        mediaController.setAnchorView(videoView);

        videoView.start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Fire up the OpenCV engine
        if (OpenCVLoader.initDebug()) {
            Log.d(TAG, "OpenCV initialized successfully");
            javaCameraView.enableView();
        } else {
            Log.e(TAG, "OpenCV initialization failed");
            Toast.makeText(this, "OpenCV init failed", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (javaCameraView != null) {
            javaCameraView.disableView();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (javaCameraView != null) {
            javaCameraView.disableView();
        }
    }

    @Override
    public void onCameraViewStarted(int width, int height) {
    }

    @Override
    public void onCameraViewStopped() { }

    @Override
    public Mat onCameraFrame(CameraBridgeViewBase.CvCameraViewFrame inputFrame) {
        // 1. Get the raw landscape camera frame
        Mat mRgba = inputFrame.rgba();

        // 2. Create empty matrices to hold our data
        Mat mHsv = new Mat();
        Mat mMask = new Mat();
        Mat mResult = new Mat();

        // 3. Convert the frame from RGBA to HSV
        // (OpenCV requires an intermediate step through RGB first)
        org.opencv.imgproc.Imgproc.cvtColor(mRgba, mHsv, org.opencv.imgproc.Imgproc.COLOR_RGBA2RGB);
        org.opencv.imgproc.Imgproc.cvtColor(mHsv, mHsv, org.opencv.imgproc.Imgproc.COLOR_RGB2HSV);

        // 4. Define the exact HSV range for "Plant Green" (Chlorophyll)
        // Hue: ~35 to ~85 covers most natural greens
        org.opencv.core.Scalar lowerGreen = new org.opencv.core.Scalar(35, 40, 40);
        org.opencv.core.Scalar upperGreen = new org.opencv.core.Scalar(85, 255, 255);

        // 5. Create a black-and-white mask (White = Green detected, Black = Ignore)
        org.opencv.core.Core.inRange(mHsv, lowerGreen, upperGreen, mMask);

        // 6. Apply the mask to the original video feed
        // This will black out everything that isn't green
        org.opencv.core.Core.bitwise_and(mRgba, mRgba, mResult, mMask);

        // 7. CRITICAL: Memory Cleanup!
        // If we don't release these, the phone's RAM will explode in about 30 seconds
        mHsv.release();
        mMask.release();
        mRgba.release(); // We don't need the original frame anymore, just the result

        // 8. Push the isolated green feed to the screen
        return mResult;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // The user just tapped "Allow". Fire it up!
                javaCameraView.setCameraPermissionGranted();
            } else {
                Toast.makeText(this, "We need the camera to scan leaves!", Toast.LENGTH_LONG).show();
            }
        }
    }
}