

Txn ----> Save order ---> Create OrderPlacedEvent ---> Save OutboxEvent ---> Successful --->

    Successful ---> Yes  -----> Commit Both Records

    Successful ---> No --------> Rollback both records



That's why we previously decided to separate OrderPersistenceService from OrderService.
It fits this pattern very well.