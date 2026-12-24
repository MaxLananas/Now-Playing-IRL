package com.nowplayingirl.client.hud;

public class HudAnimator {
    
    // Animation d'apparition/disparition
    private float visibility = 0f;
    private float targetVisibility = 0f;
    private static final float FADE_SPEED = 0.08f;
    
    // Rotation de la pochette
    private float albumRotation = 0f;
    private float rotationSpeed = 1f;
    
    // Animation de la note qui dort
    private float sleepingNotePhase = 0f;
    private float sleepingNoteY = 0f;
    
    // Animation de slide
    private float slideOffset = 50f;
    private float targetSlideOffset = 0f;
    private static final float SLIDE_SPEED = 0.15f;
    
    // Animation de pulsation (quand musique joue)
    private float pulsePhase = 0f;
    
    // Nouveau média détecté - animation de bounce
    private float bouncePhase = 0f;
    private boolean isBouncing = false;
    
    public void update(float deltaTime, boolean hasMedia, float configRotationSpeed) {
        this.rotationSpeed = configRotationSpeed;
        // deltaTime is in 60fps-frame units. It was previously ignored, making
        // every animation run twice as fast at 120fps. Clamp it so tab-outs /
        // hitches don't teleport animations.
        float dt = (deltaTime > 0f && Float.isFinite(deltaTime)) ? Math.min(deltaTime, 3f) : 1f;

        // Update target visibility
        targetVisibility = hasMedia ? 1f : 0.7f; // Légèrement visible même sans média

        // Smooth visibility transition
        float fade = FADE_SPEED * dt;
        if (visibility < targetVisibility) {
            visibility = Math.min(visibility + fade, targetVisibility);
        } else if (visibility > targetVisibility) {
            visibility = Math.max(visibility - fade, targetVisibility);
        }

        // Slide animation (exponential decay, frame-rate independent)
        if (slideOffset > targetSlideOffset) {
            slideOffset = Math.max(slideOffset * (float) Math.pow(1f - SLIDE_SPEED, dt), targetSlideOffset);
            if (slideOffset < 0.5f) slideOffset = 0f;
        }

        // Album rotation (continuous). When rotation is turned OFF (speed 0),
        // glide back to upright instead of freezing mid-spin (reported bug:
        // cover left upside-down after disabling rotation).
        if (rotationSpeed <= 0f) {
            // Shortest angular distance to upright, in [-180, 180)
            float wrapped = albumRotation - 360f * Math.round(albumRotation / 360f);
            if (Math.abs(wrapped) < 0.5f) albumRotation = 0f;
            else albumRotation -= wrapped * (1f - (float) Math.pow(0.85, dt));
            if (albumRotation >= 360f) albumRotation -= 360f;
            if (albumRotation < 0f) albumRotation += 360f;
        } else if (hasMedia) {
            albumRotation += rotationSpeed * 0.5f * dt;
            if (albumRotation >= 360f) albumRotation -= 360f;
        }

        // Sleeping note animation
        if (!hasMedia) {
            sleepingNotePhase += 0.05f * dt;
            sleepingNoteY = (float) Math.sin(sleepingNotePhase) * 3f;
        }

        // Pulse animation
        pulsePhase += 0.1f * dt;

        // Bounce animation
        if (isBouncing) {
            bouncePhase += 0.15f * dt;
            if (bouncePhase >= Math.PI) {
                bouncePhase = 0f;
                isBouncing = false;
            }
        }
    }
    
    public void triggerAppear() {
        slideOffset = 100f;
        targetSlideOffset = 0f;
        visibility = 0f;
        isBouncing = true;
        bouncePhase = 0f;
    }
    
    public void triggerDisappear() {
        targetVisibility = 0f;
    }
    
    public float getVisibility() { return visibility; }
    public float getAlbumRotation() { return albumRotation; }
    public float getSlideOffset() { return slideOffset; }
    public float getSleepingNoteY() { return sleepingNoteY; }
    public float getSleepingNotePhase() { return sleepingNotePhase; }
    
    public float getPulseScale() {
        return 1f + (float) Math.sin(pulsePhase) * 0.02f;
    }
    
    public float getBounceOffset() {
        if (!isBouncing) return 0f;
        return (float) Math.sin(bouncePhase) * 5f;
    }
    
    public boolean isFullyHidden() {
        return visibility < 0.01f;
    }
}