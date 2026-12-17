import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.*;

class DocumentTest {
    private Document doc;

    @BeforeEach
    void setUp() {
        doc = new Document("Title", "Original");
    }

    private void prepareInReview() {
        doc.submit();
    }

    private void preparePublished() {
        prepareInReview();
        doc.approve();
    }

    private void prepareArchived() {
        preparePublished();
        doc.archive();
    }

    private void checkDocument(DocumentStatus status, String content) {
        assertEquals(status, doc.getStatus());
        assertEquals("Title", doc.getTitle());
        assertEquals(content, doc.getContent());
    }

    private void checkInvalidOperation(Executable operation) {
        DocumentStatus status = doc.getStatus();
        String title = doc.getTitle();
        String content = doc.getContent();

        assertThrows(IllegalStateException.class, operation);

        assertEquals(status, doc.getStatus());
        assertEquals(title, doc.getTitle());
        assertEquals(content, doc.getContent());
    }

    @Test
    void newDocumentStartsInDraft() {
        checkDocument(DocumentStatus.DRAFT, "Original");
    }

    @Test
    void editWhenDraft() {
        doc.edit("Updated");
        checkDocument(DocumentStatus.DRAFT, "Updated");
    }

    @Test
    void submitWhenDraft() {
        doc.submit();
        checkDocument(DocumentStatus.IN_REVIEW, "Original");
    }

    @Test
    void cannotApproveWhenDraft() {
        checkInvalidOperation(doc::approve);
    }

    @Test
    void cannotRejectWhenDraft() {
        checkInvalidOperation(doc::reject);
    }

    @Test
    void cannotUnpublishWhenDraft() {
        checkInvalidOperation(doc::unpublish);
    }

    @Test
    void cannotArchiveWhenDraft() {
        checkInvalidOperation(doc::archive);
    }

    @Test
    void cannotRestoreWhenDraft() {
        checkInvalidOperation(doc::restore);
    }

    @Test
    void cannotEditWhenInReview() {
        prepareInReview();
        checkInvalidOperation(() -> doc.edit("Changed"));
    }

    @Test
    void cannotSubmitWhenInReview() {
        prepareInReview();
        checkInvalidOperation(doc::submit);
    }

    @Test
    void approveWhenInReview() {
        prepareInReview();
        doc.approve();
        checkDocument(DocumentStatus.PUBLISHED, "Original");
    }

    @Test
    void rejectWhenInReview() {
        prepareInReview();
        doc.reject();
        checkDocument(DocumentStatus.DRAFT, "Original");
    }

    @Test
    void cannotUnpublishWhenInReview() {
        prepareInReview();
        checkInvalidOperation(doc::unpublish);
    }

    @Test
    void cannotArchiveWhenInReview() {
        prepareInReview();
        checkInvalidOperation(doc::archive);
    }

    @Test
    void cannotRestoreWhenInReview() {
        prepareInReview();
        checkInvalidOperation(doc::restore);
    }

    @Test
    void cannotEditWhenPublished() {
        preparePublished();
        checkInvalidOperation(() -> doc.edit("Changed"));
    }

    @Test
    void cannotSubmitWhenPublished() {
        preparePublished();
        checkInvalidOperation(doc::submit);
    }

    @Test
    void cannotApproveWhenPublished() {
        preparePublished();
        checkInvalidOperation(doc::approve);
    }

    @Test
    void cannotRejectWhenPublished() {
        preparePublished();
        checkInvalidOperation(doc::reject);
    }

    @Test
    void unpublishWhenPublished() {
        preparePublished();
        doc.unpublish();
        checkDocument(DocumentStatus.DRAFT, "Original");
    }

    @Test
    void archiveWhenPublished() {
        preparePublished();
        doc.archive();
        checkDocument(DocumentStatus.ARCHIVED, "Original");
    }

    @Test
    void cannotRestoreWhenPublished() {
        preparePublished();
        checkInvalidOperation(doc::restore);
    }

    @Test
    void cannotEditWhenArchived() {
        prepareArchived();
        checkInvalidOperation(() -> doc.edit("Changed"));
    }

    @Test
    void cannotSubmitWhenArchived() {
        prepareArchived();
        checkInvalidOperation(doc::submit);
    }

    @Test
    void cannotApproveWhenArchived() {
        prepareArchived();
        checkInvalidOperation(doc::approve);
    }

    @Test
    void cannotRejectWhenArchived() {
        prepareArchived();
        checkInvalidOperation(doc::reject);
    }

    @Test
    void cannotUnpublishWhenArchived() {
        prepareArchived();
        checkInvalidOperation(doc::unpublish);
    }

    @Test
    void cannotArchiveWhenArchived() {
        prepareArchived();
        checkInvalidOperation(doc::archive);
    }

    @Test
    void restoreWhenArchived() {
        prepareArchived();
        doc.restore();
        checkDocument(DocumentStatus.PUBLISHED, "Original");
    }

    @Test
    void completePublishingCycle() {
        doc.edit("Version 2");
        doc.submit();
        checkDocument(DocumentStatus.IN_REVIEW, "Version 2");
        doc.reject();
        checkDocument(DocumentStatus.DRAFT, "Version 2");

        doc.edit("Version 3");
        doc.submit();
        checkDocument(DocumentStatus.IN_REVIEW, "Version 3");
        doc.approve();
        checkDocument(DocumentStatus.PUBLISHED, "Version 3");
        checkInvalidOperation(() -> doc.edit("Invalid"));

        doc.archive();
        checkDocument(DocumentStatus.ARCHIVED, "Version 3");
        doc.restore();
        checkDocument(DocumentStatus.PUBLISHED, "Version 3");
        doc.unpublish();
        checkDocument(DocumentStatus.DRAFT, "Version 3");
        doc.edit("Version 4");
        checkDocument(DocumentStatus.DRAFT, "Version 4");
    }

    @Test
    void documentsWorkIndependently() {
        Document second = new Document("Second", "Second content");
        preparePublished();
        second.edit("Updated content");

        checkDocument(DocumentStatus.PUBLISHED, "Original");
        assertEquals(DocumentStatus.DRAFT, second.getStatus());
        assertEquals("Updated content", second.getContent());

        second.submit();
        doc.archive();
        checkDocument(DocumentStatus.ARCHIVED, "Original");
        assertEquals(DocumentStatus.IN_REVIEW, second.getStatus());
        assertEquals("Second", second.getTitle());
        assertEquals("Updated content", second.getContent());
    }
}
