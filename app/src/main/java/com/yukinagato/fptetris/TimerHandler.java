package com.yukinagato.fptetris;

import android.os.Handler;
import android.os.Looper;
import java.util.HashMap;
import java.util.Map;

public class TimerHandler {
    private Handler handler;
    private Map<String, Runnable> timerTasks;
    private Map<String, Runnable> currentTimers;
    
    public TimerHandler() {
        handler = new Handler(Looper.getMainLooper());
        timerTasks = new HashMap<>();
        currentTimers = new HashMap<>();
    }
    
    // Register a timer task with a name
    public void registerTimer(String timerName, Runnable task) {
        timerTasks.put(timerName, task);
    }
    
    // Start a timer with specified delay in milliseconds
    public void startTimer(long delayMs, String timerName) {
        stopTimer(timerName); // Cancel any existing timer with this name
        
        Runnable task = timerTasks.get(timerName);
        if (task != null) {
            Runnable wrappedTask = new Runnable() {
                @Override
                public void run() {
                    currentTimers.remove(timerName);
                    task.run();
                }
            };
            
            currentTimers.put(timerName, wrappedTask);
            handler.postDelayed(wrappedTask, delayMs);
        }
    }
    
    // Stop a specific timer
    public void stopTimer(String timerName) {
        Runnable existingTask = currentTimers.get(timerName);
        if (existingTask != null) {
            handler.removeCallbacks(existingTask);
            currentTimers.remove(timerName);
        }
    }
    
    // Stop all timers
    public void stopAllTimers() {
        for (Runnable task : currentTimers.values()) {
            handler.removeCallbacks(task);
        }
        currentTimers.clear();
    }
    
    // Check if a timer is currently running
    public boolean isTimerRunning(String timerName) {
        return currentTimers.containsKey(timerName);
    }
    
    // Get count of running timers
    public int getRunningTimerCount() {
        return currentTimers.size();
    }
}
