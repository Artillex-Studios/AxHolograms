package com.artillexstudios.axholograms.data;

import com.artillexstudios.axapi.config.adapters.MapConfigurationGetter;
import com.artillexstudios.axapi.hologram.page.HologramPage;
import com.artillexstudios.axapi.packetentity.meta.entity.DisplayMeta;
import com.artillexstudios.axapi.utils.Quaternion;
import com.artillexstudios.axapi.utils.Vector3f;
import com.artillexstudios.axapi.utils.logging.LogUtils;
import com.artillexstudios.axholograms.api.holograms.data.DisplayHologramPageData;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public abstract class DisplayEntityHologramPageData implements DisplayHologramPageData {
    private final DisplayEntityHologramPageData common;
    private Runnable changeListener;
    private Vector3f translation;
    private Vector3f scale;
    private Quaternion rotationLeft;
    private Quaternion rotationRight;
    private DisplayMeta.BillboardConstrain billboardConstrain;
    private Integer brightnessOverride;
    private Float viewRange;
    private Float shadowRadius;
    private Float shadowStrength;
    private Float width;
    private Float height;
    private Integer glowColorOverride;

    public DisplayEntityHologramPageData(DisplayEntityHologramPageData common) {
        this.common = common;
    }

    @Override
    public Vector3f getTranslation() {
        return this.translation == null && this.getCommon() != null ? this.getCommon().translation : this.translation;
    }

    @Override
    public void setTranslation(Vector3f translation) {
        boolean changed = !Objects.equals(this.translation, translation);
        this.translation = translation;

        if (changed) {
            this.getChangeListener().run();
        }
    }

    @Override
    public Vector3f getScale() {
        return this.scale == null && this.getCommon() != null ? this.getCommon().scale : this.scale;
    }

    @Override
    public void setScale(Vector3f scale) {
        boolean changed = !Objects.equals(this.scale, scale);
        this.scale = scale;

        if (changed) {
            this.getChangeListener().run();
        }
    }

    @Override
    public Quaternion getRotationLeft() {
        return this.rotationLeft == null && this.getCommon() != null ? this.getCommon().rotationLeft : this.rotationLeft;
    }

    @Override
    public void setRotationLeft(Quaternion rotationLeft) {
        boolean changed = !Objects.equals(this.rotationLeft, rotationLeft);
        this.rotationLeft = rotationLeft;

        if (changed) {
            this.getChangeListener().run();
        }
    }

    @Override
    public Quaternion getRotationRight() {
        return this.rotationRight == null && this.getCommon() != null ? this.getCommon().rotationRight : this.rotationRight;
    }

    @Override
    public void setRotationRight(Quaternion rotationRight) {
        boolean changed = !Objects.equals(this.rotationRight, rotationRight);
        this.rotationRight = rotationRight;

        if (changed) {
            this.getChangeListener().run();
        }
    }

    @Override
    public DisplayMeta.BillboardConstrain getBillboardConstrain() {
        return this.billboardConstrain == null && this.getCommon() != null ? this.getCommon().billboardConstrain : this.billboardConstrain;
    }

    @Override
    public void setBillboardConstrain(DisplayMeta.BillboardConstrain billboardConstrain) {
        boolean changed = !Objects.equals(this.billboardConstrain, billboardConstrain);
        this.billboardConstrain = billboardConstrain;

        if (changed) {
            this.getChangeListener().run();
        }
    }

    @Nullable
    @Override
    public Integer getBrightnessOverride() {
        return this.brightnessOverride == null && this.getCommon() != null ? this.getCommon().brightnessOverride : this.brightnessOverride;
    }

    @Override
    public void setBrightnessOverride(@Nullable Integer brightnessOverride) {
        boolean changed = !Objects.equals(this.brightnessOverride, brightnessOverride);
        this.brightnessOverride = brightnessOverride;

        if (changed) {
            this.getChangeListener().run();
        }
    }

    @Nullable
    @Override
    public Float getViewRange() {
        return this.viewRange == null && this.getCommon() != null ? this.getCommon().viewRange : this.viewRange;
    }


    @Override
    public void setViewRange(@Nullable Float viewRange) {
        boolean changed = !Objects.equals(this.viewRange, viewRange);
        this.viewRange = viewRange;

        if (changed) {
            this.getChangeListener().run();
        }
    }

    @Nullable
    @Override
    public Float getShadowRadius() {
        return this.shadowRadius == null && this.getCommon() != null ? this.getCommon().shadowRadius : this.shadowRadius;
    }

    @Override
    public void setShadowRadius(@Nullable Float shadowRadius) {
        boolean changed = !Objects.equals(this.shadowRadius, shadowRadius);
        this.shadowRadius = shadowRadius;

        if (changed) {
            this.getChangeListener().run();
        }
    }

    @Nullable
    @Override
    public Float getShadowStrength() {
        return this.shadowStrength == null && this.getCommon() != null ? this.getCommon().shadowStrength : this.shadowStrength;
    }

    @Override
    public void setShadowStrength(@Nullable Float shadowStrength) {
        boolean changed = !Objects.equals(this.shadowStrength, shadowStrength);
        this.shadowStrength = shadowStrength;

        if (changed) {
            this.getChangeListener().run();
        }
    }

    @Nullable
    @Override
    public Float getWidth() {
        return this.width == null && this.getCommon() != null ? this.getCommon().width : this.width;
    }

    @Override
    public void setWidth(@Nullable Float width) {
        boolean changed = !Objects.equals(this.width, width);
        this.width = width;

        if (changed) {
            this.getChangeListener().run();
        }
    }

    @Nullable
    @Override
    public Float getHeight() {
        return this.height == null && this.getCommon() != null ? this.getCommon().height : this.height;
    }

    @Override
    public void setHeight(@Nullable Float height) {
        boolean changed = !Objects.equals(this.height, height);
        this.height = height;

        if (changed) {
            this.getChangeListener().run();
        }
    }

    @Nullable
    @Override
    public Integer getGlowColorOverride() {
        return this.glowColorOverride == null && this.getCommon() != null ? this.getCommon().glowColorOverride : this.glowColorOverride;
    }

    @Override
    public void setGlowColorOverride(@Nullable Integer glowColorOverride) {
        boolean changed = !Objects.equals(this.glowColorOverride, glowColorOverride);
        this.glowColorOverride = glowColorOverride;

        if (changed) {
            this.getChangeListener().run();
        }
    }

    @Override
    public void setChangeListener(Runnable changeListener) {
        this.changeListener = changeListener;
    }

    @Override
    public void apply(HologramPage<?, ?> page) {
        DisplayMeta meta = (DisplayMeta) page.getEntityMeta();
        if (this.getTranslation() != null) {
            meta.translation(this.getTranslation());
        }

        if (this.getScale() != null) {
            meta.scale(this.getScale());
        }

        if (this.getRotationLeft() != null) {
            meta.rotationLeft(this.getRotationLeft());
        }

        if (this.getRotationRight() != null) {
            meta.rotationRight(this.getRotationLeft());
        }

        if (this.getBillboardConstrain() != null) {
            meta.billboardConstrain(this.getBillboardConstrain());
        }

        if (this.getBrightnessOverride() != null) {
            meta.brightnessOverride(this.getBrightnessOverride());
        }

        if (this.getViewRange() != null) {
            meta.viewRange(this.getViewRange());
        }

        if (this.getShadowRadius() != null) {
            meta.shadowRadius(this.getShadowRadius());
        }

        if (this.getShadowStrength() != null) {
            meta.shadowStrength(this.getShadowStrength());
        }

        if (this.getWidth() != null) {
            meta.width(this.getWidth());
        }

        if (this.getHeight() != null) {
            meta.height(this.getHeight());
        }

        if (this.getGlowColorOverride() != null) {
            meta.glowColorOverride(this.getGlowColorOverride());
        }
    }

    @Override
    public void serialize(Map<String, Object> map) {
        if (this.translation != null) {
            Map<String, Float> translation = new HashMap<>();
            translation.put("x", this.translation.x());
            translation.put("y", this.translation.y());
            translation.put("z", this.translation.z());
            map.put("translation", translation);
        }

        if (this.scale != null) {
            Map<String, Float> scale = new HashMap<>();
            scale.put("x", this.scale.x());
            scale.put("y", this.scale.y());
            scale.put("z", this.scale.z());
            map.put("scale", scale);
        }

        if (this.rotationLeft != null) {
            Map<String, Float> rotationLeft = new HashMap<>();
            rotationLeft.put("x", this.rotationLeft.x());
            rotationLeft.put("y", this.rotationLeft.y());
            rotationLeft.put("z", this.rotationLeft.z());
            rotationLeft.put("w", this.rotationLeft.w());
            map.put("rotation-left", rotationLeft);
        }

        if (this.rotationRight != null) {
            Map<String, Float> rotationRight = new HashMap<>();
            rotationRight.put("x", this.rotationRight.x());
            rotationRight.put("y", this.rotationRight.y());
            rotationRight.put("z", this.rotationRight.z());
            rotationRight.put("w", this.rotationRight.w());
            map.put("rotation-right", rotationRight);
        }

        if (this.billboardConstrain != null) {
            map.put("billboard-constrain", this.billboardConstrain.name());
        }

        if (this.brightnessOverride != null) {
            map.put("brightness-override", this.brightnessOverride);
        }

        if (this.viewRange != null) {
            map.put("view-range", this.viewRange);
        }

        if (this.shadowRadius != null) {
            map.put("shadow-radius", this.shadowRadius);
        }

        if (this.shadowStrength != null) {
            map.put("shadow-strength", this.shadowStrength);
        }

        if (this.width != null) {
            map.put("width", this.width);
        }

        if (this.height != null) {
            map.put("height", this.height);
        }

        if (this.glowColorOverride != null) {
            map.put("glow-color-override", this.glowColorOverride);
        }
    }

    @Override
    public void deserialize(MapConfigurationGetter data) {
        MapConfigurationGetter translation = data.getConfiguration("translation");
        if (translation.wrapped() != null) {
            Float x = translation.getFloat("x");
            Float y = translation.getFloat("y");
            Float z = translation.getFloat("z");
            if (x != null && y != null && z != null) {
                this.setTranslation(new Vector3f(x, y, z));
            } else {
                LogUtils.warn("Failed to load translation for hologram!");
            }
        }

        MapConfigurationGetter scale = data.getConfiguration("scale");
        if (scale.wrapped() != null) {
            Float x = scale.getFloat("x");
            Float y = scale.getFloat("y");
            Float z = scale.getFloat("z");
            if (x != null && y != null && z != null) {
                this.setScale(new Vector3f(x, y, z));
            } else {
                LogUtils.warn("Failed to load scale for hologram!");
            }
        }

        MapConfigurationGetter rotationLeft = data.getConfiguration("rotation-left");
        if (rotationLeft.wrapped() != null) {
            Float x = rotationLeft.getFloat("x");
            Float y = rotationLeft.getFloat("y");
            Float z = rotationLeft.getFloat("z");
            Float w = rotationLeft.getFloat("w");
            if (x != null && y != null && z != null && w != null) {
                this.setRotationLeft(new Quaternion(x, y, z, w));
            } else {
                LogUtils.warn("Failed to load rotation-left for hologram!");
            }
        }

        MapConfigurationGetter rotationRight = data.getConfiguration("rotation-right");
        if (rotationRight.wrapped() != null) {
            Float x = rotationRight.getFloat("x");
            Float y = rotationRight.getFloat("y");
            Float z = rotationRight.getFloat("z");
            Float w = rotationRight.getFloat("w");
            if (x != null && y != null && z != null && w != null) {
                this.setRotationRight(new Quaternion(x, y, z, w));
            } else {
                LogUtils.warn("Failed to load rotation-right for hologram!");
            }
        }

        DisplayMeta.BillboardConstrain billboardConstrain = data.getEnum("billboard-constrain", DisplayMeta.BillboardConstrain.class);
        if (billboardConstrain != null) {
            this.setBillboardConstrain(billboardConstrain);
        }

        Integer brightnessOverride = data.getInteger("brightness-override");
        if (brightnessOverride != null) {
            this.setBrightnessOverride(brightnessOverride);
        }

        Float viewRange = data.getFloat("view-range");
        if (viewRange != null) {
            this.setViewRange(viewRange);
        }

        Float shadowRadius = data.getFloat("shadow-radius");
        if (shadowRadius != null) {
            this.setShadowRadius(shadowRadius);
        }

        Float shadowStrength = data.getFloat("shadow-strength");
        if (shadowStrength != null) {
            this.setShadowStrength(shadowStrength);
        }

        Float width = data.getFloat("width");
        if (width != null) {
            this.setWidth(width);
        }

        Float height = data.getFloat("height");
        if (height != null) {
            this.setHeight(height);
        }

        Integer glowColorOverride = data.getInteger("glow-color-override");
        if (glowColorOverride != null) {
            this.setGlowColorOverride(glowColorOverride);
        }
    }

    public DisplayEntityHologramPageData getCommon() {
        return this.common;
    }

    @Override
    public Runnable getChangeListener() {
        return this.changeListener == null ? () -> {
        } : this.changeListener;
    }
}
