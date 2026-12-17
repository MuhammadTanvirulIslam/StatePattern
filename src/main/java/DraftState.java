class DraftState implements DocumentState {
    @Override
    public DocumentStatus getStatus() {
        return DocumentStatus.DRAFT;
    }

    @Override
    public void edit(Document document, String content) {
        document.updateContent(content);
    }

    @Override
    public void submit(Document document) {
        document.setState(new InReviewState());
    }
}
