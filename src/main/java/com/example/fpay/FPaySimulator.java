package com.example.fpay;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.text.Text;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class FPaySimulator implements ClientModInitializer {
    private static final BigDecimal TAX_RATE = new BigDecimal("0.02");
    private static final Map<String, BigDecimal> BALANCES = new ConcurrentHashMap<>();

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("fpay")
                .then(ClientCommandManager.argument("ign", StringArgumentType.word())
                .then(ClientCommandManager.argument("amount", DoubleArgumentType.doubleArg(0.01))
                .executes(ctx -> {
                    String ign = StringArgumentType.getString(ctx, "ign");
                    double raw = DoubleArgumentType.getDouble(ctx, "amount");
                    if (!Double.isFinite(raw) || raw > 9.0e15) {
                        ctx.getSource().sendError(Text.literal("[SIMULATION] Amount is outside the supported range."));
                        return 0;
                    }
                    BigDecimal gross = BigDecimal.valueOf(raw).setScale(2, RoundingMode.HALF_UP);
                    BigDecimal tax = gross.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
                    BigDecimal received = gross.subtract(tax).setScale(2, RoundingMode.HALF_UP);
                    String key = ign.toLowerCase(Locale.ROOT);
                    BigDecimal updated = BALANCES.merge(key, received, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
                    String taxText = money(tax);
                    ctx.getSource().sendFeedback(Text.literal("[SIMULATION] " + ign + " has " + money(updated)));
                    ctx.getSource().sendFeedback(Text.literal("[SIMULATION] You paid " + ign + " " + money(gross) + " (" + taxText + " tax / 2%)"));
                    ctx.getSource().sendFeedback(Text.literal("[SIMULATION] " + ign + " has " + money(updated)));
                    return 1;
                }))));

            dispatcher.register(ClientCommandManager.literal("vbal")
                .then(ClientCommandManager.argument("ign", StringArgumentType.word())
                .executes(ctx -> {
                    String ign = StringArgumentType.getString(ctx, "ign");
                    BigDecimal balance = BALANCES.getOrDefault(ign.toLowerCase(Locale.ROOT), BigDecimal.ZERO.setScale(2));
                    ctx.getSource().sendFeedback(Text.literal("[SIMULATION] " + ign + " has " + money(balance)));
                    ctx.getSource().sendFeedback(Text.literal("[SIMULATION ONLY] This is a local estimate, not a Donut SMP balance."));
                    return 1;
                })));

            dispatcher.register(ClientCommandManager.literal("vbalclear").executes(ctx -> {
                BALANCES.clear();
                ctx.getSource().sendFeedback(Text.literal("[SIMULATION] All local simulated balances cleared."));
                return 1;
            }));
        });
    }

    private static String money(BigDecimal value) {
        return "$" + value.stripTrailingZeros().toPlainString();
    }
}
