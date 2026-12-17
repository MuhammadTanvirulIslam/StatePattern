# Document Publishing System

This project implements a document publishing system using the State design pattern. A document can be in four different states: Draft, InReview, Published and Archived. 
Each state determines which operations can be performed on the document.

## Delegation

The Document class stores a reference to the current state. Whenever an operation is called, the Document forwards the request to the corresponding method of the current state.

For example, when submit() is called on a draft document, 
DraftState handles the request and changes the document status to InReview.

## Transition Management

Each concrete state is responsible for managing its own transitions. DraftState allows editing and submission.
InReviewState allows approval and rejection. PublishedState allows unpublishing and archiving, 
while ArchivedState allows
restoring the document.

The DocumentStatus enum is used to retrieve the current status.

## Invalid Operations

The DocumentState interfac provides default methods that throw IllegalStateException for invalid operations.

Each concrete state overrides only the operations it supports
Since invalid operations throw an exception before making
any changes, the title, content and current state remain
unchanged.

## Optional Challenge - 

I added ArchivedState to support archiving published documents. I also added ARCHIVED to the DocumentStatus enum and introduced archive() and restore() in DocumentState and Document.

PublishedState was modified to allow archiving, while
ArchivedState allows restoring a document to Published.

Adding these operations required changes to the common interface and 
the Document class so that the new operations could be accessed through the existing design. The other states use the default implementation to reject these operations.





## Note:
The project contains 31 test cases covering all valid and invalid operations, the initial state, a complete publishing cycle and independent documents.

