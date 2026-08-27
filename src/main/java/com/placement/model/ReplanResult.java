package com.placement.model;

import java.util.ArrayList;
import java.util.List;

public class ReplanResult {
    private List<String> moved = new ArrayList<>();
    private List<String> cancelled = new ArrayList<>();
    private List<String> unchanged = new ArrayList<>();
    private List<String> reasons = new ArrayList<>();

    public List<String> getMoved() { return moved; }
    public void setMoved(List<String> moved) { this.moved = moved; }
    public List<String> getCancelled() { return cancelled; }
    public void setCancelled(List<String> cancelled) { this.cancelled = cancelled; }
    public List<String> getUnchanged() { return unchanged; }
    public void setUnchanged(List<String> unchanged) { this.unchanged = unchanged; }
    public List<String> getReasons() { return reasons; }
    public void setReasons(List<String> reasons) { this.reasons = reasons; }
}
