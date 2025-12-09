package io.github.some_example_name;

public class GameStateManager {
    public enum State { START, READY, PLAYING, GAME_OVER }

    private State state = State.START;

    public GameStateManager(State initial) { this.state = initial; }

    public GameStateManager() { this(State.START); }

    public State getState() { return state; }

    public void setState(State s) { this.state = s; }

    public boolean isState(State s) { return this.state == s; }
}
