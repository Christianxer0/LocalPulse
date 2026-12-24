/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package utils;

/**
 *
 * @author Administrator
 */
public class Session {
    public long startTs;
    public long endTs;
    public String app;
    public String title;
    public boolean idle;
    public int switches;
    public long projectId;
    
    public long durationMs() {
        return Math.max(0L, endTs - startTs);
    }
    
}
