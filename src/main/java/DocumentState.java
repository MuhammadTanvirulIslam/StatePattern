interface DocumentState {
    DocumentStatus getStatus();

    default void edit(Document document, String content) {
        throw new IllegalStateException("Cannot edit this document");
    }


    default void submit(Document document) {
        throw new IllegalStateException("Cannot submit this document");
    }

    default void approve(Document document) {
        throw new IllegalStateException("Cannot approve this document");
    }

    default void reject(Document document) {
        throw new IllegalStateException("Cannot reject this document");
    }

    default void unpublish(Document document) {
        throw new IllegalStateException("Cannot unpublish this document");
    }

    default void archive(Document document) {
        throw new IllegalStateException("Cannot archive this document");
    }

    default void restore(Document document) {
        throw new IllegalStateException("Cannot restore this document");
    }
}
