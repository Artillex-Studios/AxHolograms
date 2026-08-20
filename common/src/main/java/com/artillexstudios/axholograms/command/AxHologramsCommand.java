package com.artillexstudios.axholograms.command;

import com.artillexstudios.axapi.packetentity.meta.entity.DisplayMeta;
import com.artillexstudios.axapi.packetentity.meta.entity.TextDisplayMeta;
import com.artillexstudios.axapi.utils.position.Location;
import com.artillexstudios.axapi.utils.MessageUtils;
import com.artillexstudios.axapi.utils.PaperUtils;
import com.artillexstudios.axapi.utils.Quaternion;
import com.artillexstudios.axapi.utils.Vector3f;
import com.artillexstudios.axholograms.AxHologramsPlugin;
import com.artillexstudios.axholograms.api.AxHologramsAPI;
import com.artillexstudios.axholograms.api.holograms.Hologram;
import com.artillexstudios.axholograms.api.holograms.type.HologramType;
import com.artillexstudios.axholograms.api.holograms.type.HologramTypes;
import com.artillexstudios.axholograms.command.argument.ArgumentTypes;
import com.artillexstudios.axholograms.config.Language;
import com.artillexstudios.axholograms.data.DisplayEntityHologramPageData;
import com.artillexstudios.axholograms.data.TextHologramPageData;
import com.artillexstudios.axholograms.hologram.HologramPage;
import dev.jorel.commandapi.CommandAPI;
import dev.jorel.commandapi.CommandAPIBukkitConfig;
import dev.jorel.commandapi.CommandAPIPaperConfig;
import dev.jorel.commandapi.CommandTree;
import dev.jorel.commandapi.arguments.BooleanArgument;
import dev.jorel.commandapi.arguments.FloatArgument;
import dev.jorel.commandapi.arguments.GreedyStringArgument;
import dev.jorel.commandapi.arguments.IntegerArgument;
import dev.jorel.commandapi.arguments.LiteralArgument;
import dev.jorel.commandapi.arguments.MultiLiteralArgument;
import dev.jorel.commandapi.arguments.StringArgument;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import java.util.Arrays;
import java.util.Locale;

public class AxHologramsCommand {

    public static void onLoad(AxHologramsPlugin plugin) {
        CommandAPI.onLoad(new CommandAPIPaperConfig(plugin)
                .setNamespace("axholograms")
        );
    }

    public static void onEnable() {
        CommandAPI.onEnable();
    }

    public static void onDisable() {
        CommandAPI.onDisable();
    }

    @SuppressWarnings("DataFlowIssue")
    public static void register() {
        new CommandTree("holograms")
                .withAliases("holograms", "axholograms", "holo", "axholo")
                .then(new LiteralArgument("create")
                        .withPermission("axholograms.command.create")
                        .then(new StringArgument("name")
                                .then(ArgumentTypes.hologramType("type")
                                        .executesPlayer((sender, args) -> {
                                            HologramType type = args.getByClass("type", HologramType.class);
                                            String name = args.getByClass("name", String.class);

                                            if (AxHologramsAPI.getInstance().getRegistry().getByName(name) != null) {
                                                MessageUtils.sendMessage(sender, Language.prefix, Language.hologramAlreadyExists, Placeholder.unparsed("name", name));
                                                return;
                                            }

                                            Hologram hologram = AxHologramsAPI.getInstance().createSaveableHologram(name, Location.create(sender.getLocation()));
                                            hologram.addPage(new HologramPage(type.createDefaultPageData(hologram.getCommonData(type))));
                                            hologram.loadWithWorld();
                                            hologram.save();
                                            AxHologramsAPI.getInstance().getRegistry().register(hologram);
                                            MessageUtils.sendMessage(sender, Language.prefix, Language.successfullyCreatedHologram, Placeholder.unparsed("name", name));
                                        })
                                )
                        )
                )
                .then(new MultiLiteralArgument("delete", "remove")
                        .withPermission("axholograms.command.delete")
                        .then(ArgumentTypes.hologram("hologram")
                                .executes((sender, args) -> {
                                    Hologram hologram = args.getByClass("hologram", Hologram.class);
                                    hologram.delete();
                                    MessageUtils.sendMessage(sender, Language.prefix, Language.successfullyDeletedHologram, Placeholder.unparsed("name", hologram.getName()));
                                })
                        )
                )
                .then(new LiteralArgument("teleport")
                        .withPermission("axholograms.command.teleport")
                        .then(ArgumentTypes.hologram("hologram")
                                .executesPlayer((sender, args) -> {
                                    Hologram hologram = args.getByClass("hologram", Hologram.class);
                                    PaperUtils.teleportAsync(sender, hologram.getLocation().toBukkit()).thenRun(() -> {
                                        MessageUtils.sendMessage(sender, Language.prefix, Language.successfullyTeleportedToHologram, Placeholder.unparsed("name", hologram.getName()));
                                    });
                                })
                        )
                )
                .then(new MultiLiteralArgument("move", "teleporthere", "tphere")
                        .withPermission("axholograms.command.move")
                        .then(ArgumentTypes.hologram("hologram")
                                .executesPlayer((sender, args) -> {
                                    Hologram hologram = args.getByClass("hologram", Hologram.class);
                                    hologram.setLocation(Location.create(sender.getLocation()));
                                    MessageUtils.sendMessage(sender, Language.prefix, Language.successfullyTeleportedHologram, Placeholder.unparsed("name", hologram.getName()));
                                })
                        )
                )
                .then(new LiteralArgument("edit")
                        .withPermission("axholograms.command.edit")
                        .then(ArgumentTypes.hologram("hologram")
                                .then(new LiteralArgument("line")
                                        .then(new LiteralArgument("add")
                                                .then(new IntegerArgument("page", 1)
                                                        .then(new GreedyStringArgument("content")
                                                                .executes((sender, args) -> {
                                                                    Hologram hologram = args.getByClass("hologram", Hologram.class);
                                                                    int pageNum = args.getByClass("page", Integer.class) - 1;
                                                                    if (pageNum > hologram.getPages().size() - 1) {
                                                                        sender.sendMessage("Index out of bounds!");
                                                                        return;
                                                                    }

                                                                    var page = hologram.getPages().get(pageNum);
                                                                    if (!(page.getData() instanceof TextHologramPageData data)) {
                                                                        return;
                                                                    }
                                                                    String contentArgument = args.getByClass("content", String.class);

                                                                    String content = data.getContent() + "\n" + contentArgument;
                                                                    data.setContent(content);
                                                                    hologram.save();
                                                                })
                                                        )
                                                )
                                                .then(new GreedyStringArgument("content")
                                                        .executes((sender, args) -> {
                                                            Hologram hologram = args.getByClass("hologram", Hologram.class);
                                                            var page = hologram.getPages().getFirst();
                                                            if (!(page.getData() instanceof TextHologramPageData data)) {
                                                                return;
                                                            }
                                                            String contentArgument = args.getByClass("content", String.class);

                                                            String content = data.getContent() + "<br>" + contentArgument;
                                                            data.setContent(content);
                                                            hologram.save();
                                                        })
                                                )
                                        )
                                        .then(new LiteralArgument("remove")
                                                .then(new IntegerArgument("line")
                                                        .executes((sender, args) -> {

                                                        })
                                                )
                                        )
                                        .then(new LiteralArgument("set")
                                                .then(new IntegerArgument("line")
                                                        .then(new GreedyStringArgument("content")
                                                                .executes((sender, args) -> {

                                                                })
                                                        )
                                                )
                                        )
                                        .then(new LiteralArgument("insert")
                                                .then(new LiteralArgument("before")
                                                        .then(new IntegerArgument("line")
                                                                .then(new GreedyStringArgument("content")

                                                                )
                                                        )

                                                )
                                                .then(new LiteralArgument("after")

                                                )
                                                .then(new IntegerArgument("line")
                                                        .executes((sender, args) -> {

                                                        })
                                                )
                                        )
                                )
                                .then(new LiteralArgument("translation")
                                        .executes((sender, args) -> {
                                            Hologram hologram = args.getByClass("hologram", Hologram.class);
                                            DisplayEntityHologramPageData data = (DisplayEntityHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                            data.setTranslation(null);
                                            hologram.save();
                                        })
                                        .then(new FloatArgument("x")
                                                .then(new FloatArgument("y")
                                                        .then(new FloatArgument("z")
                                                                .executes((sender, args) -> {
                                                                    Hologram hologram = args.getByClass("hologram", Hologram.class);
                                                                    DisplayEntityHologramPageData data = (DisplayEntityHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                                                    float x = args.getByClass("x", Float.class);
                                                                    float y = args.getByClass("y", Float.class);
                                                                    float z = args.getByClass("z", Float.class);

                                                                    data.setTranslation(new Vector3f(x, y, z));
                                                                    hologram.save();
                                                                })
                                                        )
                                                )
                                        )
                                )
                                .then(new LiteralArgument("scale")
                                        .executes((sender, args) -> {
                                            Hologram hologram = args.getByClass("hologram", Hologram.class);
                                            DisplayEntityHologramPageData data = (DisplayEntityHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                            data.setScale(null);
                                            hologram.save();
                                        })
                                        .then(new FloatArgument("x")
                                                .then(new FloatArgument("y")
                                                        .then(new FloatArgument("z")
                                                                .executes((sender, args) -> {
                                                                    Hologram hologram = args.getByClass("hologram", Hologram.class);
                                                                    DisplayEntityHologramPageData data = (DisplayEntityHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                                                    float x = args.getByClass("x", Float.class);
                                                                    float y = args.getByClass("y", Float.class);
                                                                    float z = args.getByClass("z", Float.class);

                                                                    data.setScale(new Vector3f(x, y, z));
                                                                    hologram.save();
                                                                })
                                                        )
                                                )
                                        )
                                )
                                .then(new LiteralArgument("rotationleft")
                                        .executes((sender, args) -> {
                                            Hologram hologram = args.getByClass("hologram", Hologram.class);
                                            DisplayEntityHologramPageData data = (DisplayEntityHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                            data.setRotationLeft(null);
                                            hologram.save();
                                        })
                                        .then(new FloatArgument("x")
                                                .then(new FloatArgument("y")
                                                        .then(new FloatArgument("z")
                                                                .then(new FloatArgument("w")
                                                                        .executes((sender, args) -> {
                                                                            Hologram hologram = args.getByClass("hologram", Hologram.class);
                                                                            DisplayEntityHologramPageData data = (DisplayEntityHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                                                            float x = args.getByClass("x", Float.class);
                                                                            float y = args.getByClass("y", Float.class);
                                                                            float z = args.getByClass("z", Float.class);
                                                                            float w = args.getByClass("w", Float.class);

                                                                            data.setRotationLeft(new Quaternion(x, y, z, w));
                                                                            hologram.save();
                                                                        })
                                                                )
                                                        )
                                                )
                                        )
                                )
                                .then(new LiteralArgument("rotationright")
                                        .executes((sender, args) -> {
                                            Hologram hologram = args.getByClass("hologram", Hologram.class);
                                            DisplayEntityHologramPageData data = (DisplayEntityHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                            data.setRotationLeft(null);
                                            hologram.save();
                                        })
                                        .then(new FloatArgument("x")
                                                .then(new FloatArgument("y")
                                                        .then(new FloatArgument("z")
                                                                .then(new FloatArgument("w")
                                                                        .executes((sender, args) -> {
                                                                            Hologram hologram = args.getByClass("hologram", Hologram.class);
                                                                            DisplayEntityHologramPageData data = (DisplayEntityHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                                                            float x = args.getByClass("x", Float.class);
                                                                            float y = args.getByClass("y", Float.class);
                                                                            float z = args.getByClass("z", Float.class);
                                                                            float w = args.getByClass("w", Float.class);

                                                                            data.setRotationRight(new Quaternion(x, y, z, w));
                                                                            hologram.save();
                                                                        })
                                                                )
                                                        )
                                                )
                                        )
                                )
                                .then(new LiteralArgument("billboard")
                                        .executes((sender, args) -> {
                                            Hologram hologram = args.getByClass("hologram", Hologram.class);
                                            DisplayEntityHologramPageData data = (DisplayEntityHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                            data.setBillboardConstrain(null);
                                            hologram.save();
                                        })
                                        .then(new MultiLiteralArgument("constrain", Arrays.stream(DisplayMeta.BillboardConstrain.values())
                                                        .map(DisplayMeta.BillboardConstrain::name)
                                                        .map(line -> line.toLowerCase(Locale.ENGLISH))
                                                        .toList()
                                                        .toArray(new String[0])
                                                )
                                                        .executes((sender, args) -> {
                                                            Hologram hologram = args.getByClass("hologram", Hologram.class);
                                                            String constrainName = args.getByClass("constrain", String.class);
                                                            DisplayMeta.BillboardConstrain constrain = DisplayMeta.BillboardConstrain.valueOf(constrainName.toUpperCase(Locale.ENGLISH));
                                                            DisplayEntityHologramPageData data = (DisplayEntityHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                                            data.setBillboardConstrain(constrain);
                                                            hologram.save();
                                                        })
                                        )
                                )
                                .then(new LiteralArgument("brightness")
                                        .executes((sender, args) -> {
                                            Hologram hologram = args.getByClass("hologram", Hologram.class);
                                            DisplayEntityHologramPageData data = (DisplayEntityHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                            data.setBrightnessOverride(null);
                                            hologram.save();
                                        })
                                        .then(new IntegerArgument("amount")
                                                        .executes((sender, args) -> {
                                                            Hologram hologram = args.getByClass("hologram", Hologram.class);
                                                            Integer brightnessOverride = args.getByClass("amount", Integer.class);
                                                            DisplayEntityHologramPageData data = (DisplayEntityHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                                            data.setBrightnessOverride(brightnessOverride);
                                                            hologram.save();
                                                        })
                                        )
                                )
                                .then(new LiteralArgument("viewrange")
                                        .executes((sender, args) -> {
                                            Hologram hologram = args.getByClass("hologram", Hologram.class);
                                            DisplayEntityHologramPageData data = (DisplayEntityHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                            data.setViewRange(null);
                                            hologram.save();
                                        })
                                        .then(new FloatArgument("range")
                                                .executes((sender, args) -> {
                                                    Hologram hologram = args.getByClass("hologram", Hologram.class);
                                                    Float viewRange = args.getByClass("range", Float.class);
                                                    DisplayEntityHologramPageData data = (DisplayEntityHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                                    data.setViewRange(viewRange);
                                                    hologram.save();
                                                })
                                        )
                                )
                                .then(new LiteralArgument("shadowradius")
                                        .executes((sender, args) -> {
                                            Hologram hologram = args.getByClass("hologram", Hologram.class);
                                            DisplayEntityHologramPageData data = (DisplayEntityHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                            data.setShadowRadius(null);
                                            hologram.save();
                                        })
                                        .then(new FloatArgument("radius")
                                                .executes((sender, args) -> {
                                                    Hologram hologram = args.getByClass("hologram", Hologram.class);
                                                    Float shadowRadius = args.getByClass("radius", Float.class);
                                                    DisplayEntityHologramPageData data = (DisplayEntityHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                                    data.setShadowRadius(shadowRadius);
                                                    hologram.save();
                                                })
                                        )
                                )
                                .then(new LiteralArgument("shadowstrength")
                                        .executes((sender, args) -> {
                                            Hologram hologram = args.getByClass("hologram", Hologram.class);
                                            DisplayEntityHologramPageData data = (DisplayEntityHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                            data.setShadowStrength(null);
                                            hologram.save();
                                        })
                                        .then(new FloatArgument("strength")
                                                .executes((sender, args) -> {
                                                    Hologram hologram = args.getByClass("hologram", Hologram.class);
                                                    Float shadowStrength = args.getByClass("strength", Float.class);
                                                    DisplayEntityHologramPageData data = (DisplayEntityHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                                    data.setShadowStrength(shadowStrength);
                                                    hologram.save();
                                                })
                                        )
                                )
                                .then(new LiteralArgument("width")
                                        .executes((sender, args) -> {
                                            Hologram hologram = args.getByClass("hologram", Hologram.class);
                                            DisplayEntityHologramPageData data = (DisplayEntityHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                            data.setWidth(null);
                                            hologram.save();
                                        })
                                        .then(new FloatArgument("value")
                                                .executes((sender, args) -> {
                                                    Hologram hologram = args.getByClass("hologram", Hologram.class);
                                                    Float viewRange = args.getByClass("value", Float.class);
                                                    DisplayEntityHologramPageData data = (DisplayEntityHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                                    data.setWidth(viewRange);
                                                    hologram.save();
                                                })
                                        )
                                )
                                .then(new LiteralArgument("height")
                                        .executes((sender, args) -> {
                                            Hologram hologram = args.getByClass("hologram", Hologram.class);
                                            DisplayEntityHologramPageData data = (DisplayEntityHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                            data.setHeight(null);
                                            hologram.save();
                                        })
                                        .then(new FloatArgument("value")
                                                .executes((sender, args) -> {
                                                    Hologram hologram = args.getByClass("hologram", Hologram.class);
                                                    Float viewRange = args.getByClass("value", Float.class);
                                                    DisplayEntityHologramPageData data = (DisplayEntityHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                                    data.setHeight(viewRange);
                                                    hologram.save();
                                                })
                                        )
                                )
                                .then(new LiteralArgument("glowcolor")
                                        .executes((sender, args) -> {
                                            Hologram hologram = args.getByClass("hologram", Hologram.class);
                                            DisplayEntityHologramPageData data = (DisplayEntityHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                            data.setGlowColorOverride(null);
                                            hologram.save();
                                        })
                                        .then(new IntegerArgument("color")
                                                .executes((sender, args) -> {
                                                    Hologram hologram = args.getByClass("hologram", Hologram.class);
                                                    Integer color = args.getByClass("color", Integer.class);
                                                    DisplayEntityHologramPageData data = (DisplayEntityHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                                    data.setGlowColorOverride(color);
                                                    hologram.save();
                                                })
                                        )
                                )
                                .then(new LiteralArgument("linewidth")
                                        .executes((sender, args) -> {
                                            Hologram hologram = args.getByClass("hologram", Hologram.class);
                                            TextHologramPageData data = (TextHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                            data.setLineWidth(null);
                                            hologram.save();
                                        })
                                        .then(new IntegerArgument("width")
                                                .executes((sender, args) -> {
                                                    Hologram hologram = args.getByClass("hologram", Hologram.class);
                                                    Integer lineWidth = args.getByClass("width", Integer.class);
                                                    TextHologramPageData data = (TextHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                                    data.setLineWidth(lineWidth);
                                                    hologram.save();
                                                })
                                        )
                                )
                                .then(new LiteralArgument("backgroundcolor")
                                        .executes((sender, args) -> {
                                            Hologram hologram = args.getByClass("hologram", Hologram.class);
                                            TextHologramPageData data = (TextHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                            data.setBackgroundColor(null);
                                            hologram.save();
                                        })
                                        .then(new IntegerArgument("color")
                                                .executes((sender, args) -> {
                                                    Hologram hologram = args.getByClass("hologram", Hologram.class);
                                                    Integer backgroundColor = args.getByClass("color", Integer.class);
                                                    TextHologramPageData data = (TextHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                                    data.setBackgroundColor(backgroundColor);
                                                    hologram.save();
                                                })
                                        )
                                )
                                .then(new LiteralArgument("opacity")
                                        .executes((sender, args) -> {
                                            Hologram hologram = args.getByClass("hologram", Hologram.class);
                                            TextHologramPageData data = (TextHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                            data.setTextOpacity(null);
                                            hologram.save();
                                        })
                                        .then(new IntegerArgument("value")
                                                .executes((sender, args) -> {
                                                    Hologram hologram = args.getByClass("hologram", Hologram.class);
                                                    Integer textOpacity = args.getByClass("value", Integer.class);
                                                    TextHologramPageData data = (TextHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                                    data.setTextOpacity(textOpacity.byteValue());
                                                    hologram.save();
                                                })
                                        )
                                )
                                .then(new LiteralArgument("alignment")
                                        .executes((sender, args) -> {
                                            Hologram hologram = args.getByClass("hologram", Hologram.class);
                                            TextHologramPageData data = (TextHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                            data.setAlignment(null);
                                            hologram.save();
                                        })
                                        .then(new MultiLiteralArgument("value", Arrays.stream(TextDisplayMeta.Alignment.values())
                                                        .map(TextDisplayMeta.Alignment::name)
                                                        .map(line -> line.toLowerCase(Locale.ENGLISH))
                                                        .toList()
                                                        .toArray(new String[0])
                                                )
                                                .executes((sender, args) -> {
                                                    Hologram hologram = args.getByClass("hologram", Hologram.class);
                                                    String alignmentName = args.getByClass("value", String.class);
                                                    TextDisplayMeta.Alignment alignment = TextDisplayMeta.Alignment.valueOf(alignmentName.toUpperCase(Locale.ENGLISH));
                                                    TextHologramPageData data = (TextHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                                    data.setAlignment(alignment);
                                                    hologram.save();
                                                })
                                        )
                                )
                                .then(new LiteralArgument("shadow")
                                        .executes((sender, args) -> {
                                            Hologram hologram = args.getByClass("hologram", Hologram.class);
                                            TextHologramPageData data = (TextHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                            data.setHasShadow(null);
                                            hologram.save();
                                        })
                                        .then(new BooleanArgument("value")
                                                .executes((sender, args) -> {
                                                    Hologram hologram = args.getByClass("hologram", Hologram.class);
                                                    Boolean hasShadow = args.getByClass("value", Boolean.class);
                                                    TextHologramPageData data = (TextHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                                    data.setHasShadow(hasShadow);
                                                    hologram.save();
                                                })
                                        )
                                )
                                .then(new LiteralArgument("seethrough")
                                        .executes((sender, args) -> {
                                            Hologram hologram = args.getByClass("hologram", Hologram.class);
                                            TextHologramPageData data = (TextHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                            data.setSeeThrough(null);
                                            hologram.save();
                                        })
                                        .then(new BooleanArgument("value")
                                                .executes((sender, args) -> {
                                                    Hologram hologram = args.getByClass("hologram", Hologram.class);
                                                    Boolean isSeeThrough = args.getByClass("value", Boolean.class);
                                                    TextHologramPageData data = (TextHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                                    data.setSeeThrough(isSeeThrough);
                                                    hologram.save();
                                                })
                                        )
                                )
                                .then(new LiteralArgument("defaultbackground")
                                        .executes((sender, args) -> {
                                            Hologram hologram = args.getByClass("hologram", Hologram.class);
                                            TextHologramPageData data = (TextHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                            data.setHasDefaultBackground(null);
                                            hologram.save();
                                        })
                                        .then(new BooleanArgument("value")
                                                .executes((sender, args) -> {
                                                    Hologram hologram = args.getByClass("hologram", Hologram.class);
                                                    Boolean hasDefaultBackground = args.getByClass("value", Boolean.class);
                                                    TextHologramPageData data = (TextHologramPageData) hologram.getCommonData(HologramTypes.TEXT.get());
                                                    data.setHasDefaultBackground(hasDefaultBackground);
                                                    hologram.save();
                                                })
                                        )
                                )
                        )
                )
                .then(new LiteralArgument("center")
                        .withPermission("axholograms.command.center")
                        .then(ArgumentTypes.hologram("hologram")
                                .executesPlayer((sender, args) -> {
                                    Hologram hologram = args.getByClass("hologram", Hologram.class);
                                    hologram.setLocation(hologram.getLocation().copy().toCenter());
                                    MessageUtils.sendMessage(sender, Language.prefix, Language.successfullyCenteredHologram, Placeholder.unparsed("name", hologram.getName()));
                                })
                        )
                )
                .register();
    }
}
