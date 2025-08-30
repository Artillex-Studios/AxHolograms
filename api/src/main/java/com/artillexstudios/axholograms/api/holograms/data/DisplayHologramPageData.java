package com.artillexstudios.axholograms.api.holograms.data;

import com.artillexstudios.axapi.packetentity.meta.entity.DisplayMeta;
import com.artillexstudios.axapi.utils.Quaternion;
import com.artillexstudios.axapi.utils.Vector3f;
import org.jspecify.annotations.Nullable;

public interface DisplayHologramPageData extends HologramPageData {

    Vector3f getTranslation();

    void setTranslation(Vector3f translation);

    Vector3f getScale();

    void setScale(Vector3f scale);

    Quaternion getRotationLeft();

    void setRotationLeft(Quaternion rotationLeft);

    Quaternion getRotationRight();

    void setRotationRight(Quaternion rotationRight);

    DisplayMeta.BillboardConstrain getBillboardConstrain();

    void setBillboardConstrain(DisplayMeta.BillboardConstrain billboardConstrain);

    @Nullable
    Integer getBrightnessOverride();

    void setBrightnessOverride(@Nullable Integer brightnessOverride);

    @Nullable
    Float getViewRange();

    void setViewRange(@Nullable Float viewRange);

    @Nullable
    Float getShadowRadius();

    void setShadowRadius(@Nullable Float shadowRadius);

    @Nullable
    Float getShadowStrength();

    void setShadowStrength(@Nullable Float shadowStrength);

    @Nullable
    Float getWidth();

    void setWidth(@Nullable Float width);

    @Nullable
    Float getHeight();

    void setHeight(@Nullable Float height);

    @Nullable
    Integer getGlowColorOverride();

    void setGlowColorOverride(@Nullable Integer glowColorOverride);
}
