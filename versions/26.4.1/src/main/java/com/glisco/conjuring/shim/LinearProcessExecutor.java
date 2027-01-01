package com.glisco.conjuring.shim;

import net.minecraft.nbt.CompoundTag;

public class LinearProcessExecutor<T> {
    private final LinearProcess<T> process;
    private final T target;
    boolean client = false;
    private boolean running = false;
    private int processTick = 0;
    private int lastStepTick = -1;

    LinearProcessExecutor(LinearProcess<T> process, T target) {
        this.process = process;
        this.target = target;
    }

    public void begin() {
        this.running = true;
        this.processTick = 0;
        this.lastStepTick = -1;
    }

    public void cancel() {
        if (!running) return;
        running = false;
        processTick = 0;
        if (!client) {
            for (var action : process.cancelledServer()) action.accept(this, target);
        }
    }

    public boolean running() { return running; }
    public int getProcessTick() { return processTick; }
    public T getTarget() { return target; }

    public void tick() {
        if (!running) return;
        var condition = process.condition();
        if (condition != null && !condition.test(this)) {
            cancel();
            return;
        }
        processTick++;
        if (client) {
            for (var event : process.clientEvents()) {
                if (event.tick() == processTick) event.action().accept(this, target);
            }
            if (lastStepTick != processTick) {
                lastStepTick = processTick;
                for (var step : process.clientSteps()) {
                    if (processTick >= step.from() && processTick <= step.to()) step.action().accept(this, target);
                }
            }
        } else {
            for (var event : process.serverEvents()) {
                if (event.tick() == processTick) event.action().accept(this, target);
            }
            for (var step : process.serverSteps()) {
                if (processTick >= step.from() && processTick <= step.to()) step.action().accept(this, target);
            }
        }
        if (processTick >= process.length()) {
            running = false;
            processTick = process.length();
            if (client) {
                for (var action : process.finishedClient()) action.accept(this, target);
            } else {
                for (var action : process.finishedServer()) action.accept(this, target);
            }
        }
    }

    public void writeState(CompoundTag tag) {
        tag.putBoolean("Running", running);
        tag.putInt("ProcessTick", processTick);
    }

    public void readState(CompoundTag tag) {
        running = tag.getBooleanOr("Running", false);
        processTick = tag.getIntOr("ProcessTick", 0);
    }
}
