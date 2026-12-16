package com.medicore.dto.response;

public class CareGuideResponse {
    private String reply;
    private String actionLabel;
    private String actionPath;
    private String source;
    private boolean showOptions;
    public String getReply() { return reply; }
    public void setReply(String reply) { this.reply = reply; }
    public String getActionLabel() { return actionLabel; }
    public void setActionLabel(String actionLabel) { this.actionLabel = actionLabel; }
    public String getActionPath() { return actionPath; }
    public void setActionPath(String actionPath) { this.actionPath = actionPath; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public boolean isShowOptions() { return showOptions; }
    public void setShowOptions(boolean showOptions) { this.showOptions = showOptions; }
}
