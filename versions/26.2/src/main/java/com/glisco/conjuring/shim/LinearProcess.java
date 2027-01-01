package com.glisco.conjuring.shim;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

public class LinearProcess<T> {
    private final int length;
    private final List<Step<T>> clientSteps = new ArrayList<>();
    private final List<Step<T>> serverSteps = new ArrayList<>();
    private final List<Event<T>> clientEvents = new ArrayList<>();
    private final List<Event<T>> serverEvents = new ArrayList<>();
    private final List<BiConsumer<LinearProcessExecutor<T>, T>> finishedClient = new ArrayList<>();
    private final List<BiConsumer<LinearProcessExecutor<T>, T>> finishedServer = new ArrayList<>();
    private final List<BiConsumer<LinearProcessExecutor<T>, T>> cancelledServer = new ArrayList<>();
    private Predicate<LinearProcessExecutor<T>> condition = null;

    public LinearProcess(int length) {
        this.length = length;
    }

    public LinearProcessExecutor<T> createExecutor(T target) {
        return new LinearProcessExecutor<>(this, target);
    }

    public void configureExecutor(LinearProcessExecutor<T> executor, boolean client) {
        executor.client = client;
    }

    public void runConditionally(Predicate<LinearProcessExecutor<T>> condition) {
        this.condition = condition;
    }

    Predicate<LinearProcessExecutor<T>> condition() { return condition; }

    public void addClientEvent(int tick, BiConsumer<LinearProcessExecutor<T>, T> action) {
        clientEvents.add(new Event<>(tick, action));
    }

    public void addServerEvent(int tick, BiConsumer<LinearProcessExecutor<T>, T> action) {
        serverEvents.add(new Event<>(tick, action));
    }

    public void addClientStep(int from, int to, BiConsumer<LinearProcessExecutor<T>, T> action) {
        clientSteps.add(new Step<>(from, to, action));
    }

    public void addServerStep(int from, int to, BiConsumer<LinearProcessExecutor<T>, T> action) {
        serverSteps.add(new Step<>(from, to, action));
    }

    public void whenFinishedClient(BiConsumer<LinearProcessExecutor<T>, T> action) { finishedClient.add(action); }
    public void whenFinishedServer(BiConsumer<LinearProcessExecutor<T>, T> action) { finishedServer.add(action); }
    public void onCancelledServer(BiConsumer<LinearProcessExecutor<T>, T> action) { cancelledServer.add(action); }
    public void finish() {}

    int length() { return length; }
    List<Step<T>> clientSteps() { return clientSteps; }
    List<Step<T>> serverSteps() { return serverSteps; }
    List<Event<T>> clientEvents() { return clientEvents; }
    List<Event<T>> serverEvents() { return serverEvents; }
    List<BiConsumer<LinearProcessExecutor<T>, T>> finishedClient() { return finishedClient; }
    List<BiConsumer<LinearProcessExecutor<T>, T>> finishedServer() { return finishedServer; }
    List<BiConsumer<LinearProcessExecutor<T>, T>> cancelledServer() { return cancelledServer; }

    record Step<T>(int from, int to, BiConsumer<LinearProcessExecutor<T>, T> action) {}
    record Event<T>(int tick, BiConsumer<LinearProcessExecutor<T>, T> action) {}
}
