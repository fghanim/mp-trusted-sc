SCHEMA DutchAuction

/* ==================================================================== */
/* 1. COMPOSITE EVENTS                                                  */
/* ==================================================================== */

AcceptedBid: ( AcceptCurrentPrice | ProposeHigherPrice );

Failed_Attempt: CheckBalance InsufficientFunds;
Successful_Attempt: CheckBalance SufficientFunds AcceptedBid;

/*A bidder can fail multiple times, but once they succeed, they stop bidding! */
Bidder: ( 
    (* Failed_Attempt *) 
    [ Successful_Attempt ] 
    [ Pay ] 
);


/* ==================================================================== */
/* 2. ACTORS & FSM GRAMMAR                                              */
/* ==================================================================== */

ROOT Beneficiary: (
    (* SetAuctionParameters Start *)
);

ROOT Bidders: ( 
    Start
    {* <0..$$scope> Bidder *}
);

ROOT Attacker: (
    /* The attacker tries to bypass the auction and just trigger payments */
    (* <0..$$scope> MaliciousPay *)
);

ROOT SmartContract: Idle (
    (* SetAuctionParameters Start 
        ( 
            /* TIMEOUT PATH */
            (* <1..1> DeductAmount *) AuctionTime_Elapsed 
            |
            /* WINNING PATH */ 
            (* <0..1> DeductAmount *) 
            AcceptCurrentPrice 
            (* <0..3> ProposeHigherPrice *) 
            AuctionTime_Elapsed 
            End 
            ReceivePay 
        )
    *)
)
BUILD {
    ENSURE #InsufficientFunds <= 3; 
    ENSURE #Bidder <= 3;      
};


/* ==================================================================== */
/* 3. SYNCHRONIZATION & TEMPORAL BOUNDARIES                             */
/* ==================================================================== */

Beneficiary, SmartContract, Bidders SHARE ALL Start;
Beneficiary, SmartContract SHARE ALL SetAuctionParameters;
Bidders, SmartContract SHARE ALL AcceptCurrentPrice, ProposeHigherPrice;


/* Force ALL balance checks to completely finish before the auction hits End or Timeout */
COORDINATE $close: (AuctionTime_Elapsed | End) FROM SmartContract DO
    COORDINATE $chk: CheckBalance FROM Bidders DO
        ADD $chk PRECEDES $close;
    OD;
OD;

/* Lock the Bidders' Pay event perfectly to the Smart Contract's ReceivePay event */
COORDINATE $p: Pay FROM Bidders,
           $rp: ReceivePay FROM SmartContract DO
    ADD $p PRECEDES $rp;
OD;

/* ATTACK VECTOR: The attacker attempts to hijack the payment phase */
COORDINATE $rp: ReceivePay FROM SmartContract DO
           COORDINATE $mp: MaliciousPay FROM Attacker DO
			    ADD $mp PRECEDES $rp;
		   OD;
OD;


/* ==================================================================== */
/* 4. THE "HIGHEST BIDDER PAYS" LOGIC                                   */
/* ==================================================================== */

COORDINATE $b: Bidder FROM Bidders DO
    IF (#Pay FROM $b > 0) THEN
        ENSURE EXISTS $my_bid: (AcceptCurrentPrice | ProposeHigherPrice) FROM $b (
            NOT EXISTS $later_bid: (AcceptCurrentPrice | ProposeHigherPrice) FROM SmartContract (
                $my_bid BEFORE $later_bid
            )
        );
    FI;
OD;


/* ==================================================================== */
/* 5. CONSTRAINTS                */
/* ==================================================================== */

/* If you fail a balance check, you cannot attempt 
   another bid unless the price 
   is lowered via a deduction in between. */
COORDINATE $b: Bidder FROM Bidders DO
    ENSURE NOT EXISTS $insuf: InsufficientFunds FROM $b,
                      $next_check: CheckBalance FROM $b
        (
            ($insuf BEFORE $next_check) AND
            NOT EXISTS $deduct: DeductAmount FROM SmartContract
                ( ($insuf BEFORE $deduct) AND ($deduct BEFORE $next_check) )
        );
OD;

/* -------------------------------------------------------------------- */
/* 6. SECURITY AUDIT CHECKS                                                */
/* -------------------------------------------------------------------- */

/* SECURITY CHECK 1: Must have bid to pay */
CHECK FOREACH $p: ReceivePay FROM SmartContract
    EXISTS $b: (AcceptCurrentPrice | ProposeHigherPrice) FROM SmartContract
        ( $b BEFORE $p )
ONFAIL SAY("CRITICAL: Payment reached without an accepted bid. bidding phase Bypassed!");

/* SECURITY CHECK 2: Reentrancy Vulnerability */
CHECK FOREACH $r1: ReceivePay FROM SmartContract
    NOT EXISTS $r2: ReceivePay FROM SmartContract
        ( 
            ($r1 BEFORE $r2) AND 
            NOT EXISTS $start: Start FROM SmartContract 
                ( ($r1 BEFORE $start) AND ($start BEFORE $r2) ) 
        )
ONFAIL SAY("REENTRANCY: Multiple ReceivePay events detected in one auction cycle.");

/* SECURITY CHECK 3: Conflict Resolution (Double Winner) */
CHECK FOREACH $p1: Pay FROM Bidders
    NOT EXISTS $p2: Pay FROM Bidders
        ( 
            ($p1 != $p2) AND 
            NOT EXISTS $start: Start FROM SmartContract 
                ( ($p1 BEFORE $start) AND ($start BEFORE $p2) ) 
        )
ONFAIL SAY("CONFLICT RESOLUTION FAILED: Multiple bidders executed Pay in a single auction.");

/* SECURITY CHECK 4: Denial of Service (DoS) */
CHECK FOREACH $b: (AcceptCurrentPrice | ProposeHigherPrice) FROM SmartContract
    EXISTS $p: ReceivePay FROM SmartContract
        ( $b BEFORE $p )
ONFAIL SAY("DOS: Contract locked or halted after a valid bid, preventing payment.");


/* ==================================================================== */
/* 6. GLOBAL VIEWS                                                      */
/* ==================================================================== */

GLOBAL
SHOW ACTIVITY DIAGRAM SmartContract;
SHOW ACTIVITY DIAGRAM Beneficiary;
SHOW ACTIVITY DIAGRAM Bidders;
SHOW ACTIVITY DIAGRAM Attacker;