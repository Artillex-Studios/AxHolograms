package com.artillexstudios.axholograms.api.holograms.data;

import com.artillexstudios.axapi.packetentity.meta.entity.TextDisplayMeta;
import org.jspecify.annotations.Nullable;

public interface TextDisplayHologramPageData extends DisplayHologramPageData {

    String getContent();

    void setContent(String content);

    @Nullable
    Integer getLineWidth();

    void setLineWidth(@Nullable Integer lineWidth);

    @Nullable
    Integer getBackgroundColor();

    void setBackgroundColor(@Nullable Integer backgroundColor);

    @Nullable
    Byte getTextOpacity();

    void setTextOpacity(@Nullable Byte textOpacity);

    TextDisplayMeta.Alignment getAlignment();

    void setAlignment(TextDisplayMeta.Alignment alignment);

    @Nullable
    Boolean hasShadow();

    void setHasShadow(@Nullable Boolean hasShadow);

    @Nullable
    Boolean isSeeThrough();

    void setSeeThrough(@Nullable Boolean isSeeThrough);

    @Nullable
    Boolean hasDefaultBackground();

    void setHasDefaultBackground(@Nullable Boolean hasDefaultBackground);
}
