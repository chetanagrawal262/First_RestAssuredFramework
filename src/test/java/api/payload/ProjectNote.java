package api.payload;

public class ProjectNote {

    private int projectNoteID;
    private String extProjectNoteID;
    private String noteActivityDate;
    private String noteAgent;
    private String noteCategory;
    private String notePriority;
    private String notesText;

    public int getProjectNoteID() {
        return projectNoteID;
    }

    public void setProjectNoteID(int projectNoteID) {
        this.projectNoteID = projectNoteID;
    }

    public String getExtProjectNoteID() {
        return extProjectNoteID;
    }

    public void setExtProjectNoteID(String extProjectNoteID) {
        this.extProjectNoteID = extProjectNoteID;
    }

    public String getNoteActivityDate() {
        return noteActivityDate;
    }

    public void setNoteActivityDate(String noteActivityDate) {
        this.noteActivityDate = noteActivityDate;
    }

    public String getNoteAgent() {
        return noteAgent;
    }

    public void setNoteAgent(String noteAgent) {
        this.noteAgent = noteAgent;
    }

    public String getNoteCategory() {
        return noteCategory;
    }

    public void setNoteCategory(String noteCategory) {
        this.noteCategory = noteCategory;
    }

    public String getNotePriority() {
        return notePriority;
    }

    public void setNotePriority(String notePriority) {
        this.notePriority = notePriority;
    }

    public String getNotesText() {
        return notesText;
    }

    public void setNotesText(String notesText) {
        this.notesText = notesText;
    }
}
