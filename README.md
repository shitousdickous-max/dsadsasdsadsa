# FPay Simulator (Fabric 1.21.11)

Client-only local simulation. It does not send `/pay`, alter server data, or read another player's real balance. Every output is marked `[SIMULATION]`.

## Commands
- `/fpay <IGN> <amount>` — adds the amount after 2% tax to that IGN's local simulated balance.
- `/vbal <IGN>` — displays that IGN's local simulated balance.
- `/vbalclear` — clears all simulated balances.

The simulated balance starts at `$0.00` for each IGN and is held in memory for the current game session only. Entered amount is the gross amount; 2% is deducted as tax, so the local recipient balance increases by 98%.

## Build
Requires Java 21 and Gradle 9.2.1 or newer compatible with Fabric Loom 1.14.1. From this directory run:

```sh
gradle build
```

The mod jar will be in `build/libs/`.
