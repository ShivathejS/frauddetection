package com.banking.transactionservice.entity;


//transaction lifecycle flow:
//pending-processing-completed(clean transaction)
//                   PENDING_VERIFICATION(SUSPICIOUS)
//                         COMPLETED(IF VERIFIED BY USER)
//                          FLAGGED(SAGA REFUND)
//                   FAILED
public enum TransactionStatus {
    PENDING,
    PROCESSING,
    PENDING_VERIFICATION,
    COMPLETED,
    FAILED,
    FLAGGED
}
