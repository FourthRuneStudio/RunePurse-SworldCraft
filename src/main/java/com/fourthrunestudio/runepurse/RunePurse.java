package com.fourthrunestudio.runepurse;

import com.mojang.serialization.Codec;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import java.util.function.Supplier;

@Mod(RunePurse.ID)
public final class RunePurse {
    public static final String ID = "runepurse";

    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, ID);
    private static final Supplier<AttachmentType<Long>> BALANCE = ATTACHMENTS.register("balance",
            () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("dollars"))
                    .copyOnDeath()
                    .build());

    static {
        ITEMS.registerItem("rune_coin", RuneCoin::new);
    }

    public RunePurse(IEventBus modBus) {
        ITEMS.register(modBus);
        ATTACHMENTS.register(modBus);
        NeoForge.EVENT_BUS.addListener(RunePurse::registerCommands);
    }

    private static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("money").executes(context -> {
            var source = context.getSource();
            var player = source.getPlayerOrException();
            long balance = player.getData(BALANCE);
            source.sendSuccess(() -> Component.translatable("message.runepurse.balance", balance), false);
            return 1;
        }));
    }

    private static final class RuneCoin extends Item {
        private RuneCoin(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
            if (player instanceof ServerPlayer serverPlayer) {
                ItemStack stack = serverPlayer.getItemInHand(hand);
                int deposited = stack.getCount();
                long balance = serverPlayer.getData(BALANCE);
                if (balance > Long.MAX_VALUE - deposited) {
                    serverPlayer.sendOverlayMessage(Component.translatable("message.runepurse.full"));
                    return InteractionResult.FAIL;
                }

                long updatedBalance = balance + deposited;
                serverPlayer.setItemInHand(hand, ItemStack.EMPTY);
                serverPlayer.setData(BALANCE, updatedBalance);
                serverPlayer.sendOverlayMessage(
                        Component.translatable("message.runepurse.deposit", deposited, updatedBalance));
            }
            return InteractionResult.SUCCESS;
        }
    }
}
