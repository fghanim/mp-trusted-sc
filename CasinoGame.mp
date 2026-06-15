SCHEMA CasinoGame

/* ==================================================================== */
/* 1. ACTORS & FSM GRAMMAR                                              */
/* ==================================================================== */

ROOT Operator: (
    SetGameParameters StartGame
    (* <0..2> SweetenPot *)
    [ OperatorReceivesPayout ]
);

Player: (
    (* <0..2> IncorrectGuess *)
    [ CorrectGuess ]
    [ PlayerReceivesPayout ]
);

ROOT Players: (
    StartGame
    {* <1..2> Player *}
);

ROOT Attacker: (
    (* <0..2> MaliciousTransfer *)
);

ROOT SmartContract: Idle (
    SetGameParameters StartGame
    
    /* PHASE 1: PRE-GAME FUNDING */
    (* <0..2> SweetenPot AddMoneyAmount *)
    
    /* PHASE 2: ACTIVE BETTING */
    (* <0..2> IncorrectGuess AddMoneyAmount *)
    
    /* PHASE 3: RESOLUTION */
    (
        /* EXIT Path: Timeout */
        GameTimerExpired 
        DetermineWinner
        OperatorWins 
        MoneyTransfer
        |
        /* EXIT Path: Correct Guess */
        CorrectGuess 
        DetermineWinner
        PlayerWins 
        MoneyTransfer
    )
)
BUILD {
    ENSURE #Player <= 2;
    ENSURE #IncorrectGuess <= 2;
};


/* ==================================================================== */
/* 2. SYNCHRONIZATION                                                   */
/* ==================================================================== */

Operator, SmartContract, Players SHARE ALL StartGame;
Operator, SmartContract SHARE ALL SetGameParameters, SweetenPot; 
Players, SmartContract SHARE ALL CorrectGuess, IncorrectGuess;

COORDINATE $mt: MoneyTransfer FROM SmartContract DO
    
    COORDINATE $player_pay: PlayerReceivesPayout FROM Players DO
        ADD $mt PRECEDES $player_pay;
    OD;
    
    COORDINATE $op_pay: OperatorReceivesPayout FROM Operator DO
        ADD $mt PRECEDES $op_pay;
    OD;
OD;

COORDINATE $rp: MoneyTransfer FROM SmartContract DO
    COORDINATE $mt: MaliciousTransfer FROM Attacker DO
        ADD $mt PRECEDES $rp;
    OD;
OD;


/* ==================================================================== */
/* 3. THE CASINO PAYOUT LOGIC                                           */
/* ==================================================================== */

COORDINATE $p: Player FROM Players DO
    IF (#CorrectGuess FROM $p > 0) THEN
        ENSURE #PlayerReceivesPayout FROM $p == 1;
    ELSE
        ENSURE #PlayerReceivesPayout FROM $p == 0;
    FI;
OD;

IF (#OperatorWins FROM SmartContract > 0) THEN
    ENSURE #OperatorReceivesPayout FROM Operator == 1;
ELSE
    ENSURE #OperatorReceivesPayout FROM Operator == 0;
FI;


/* ==================================================================== */
/* 4. SECURITY AUDIT CHECKS                                             */
/* ==================================================================== */

CHECK FOREACH $mt: MoneyTransfer FROM SmartContract
    EXISTS $dw: DetermineWinner FROM SmartContract
        ( $dw BEFORE $mt )
ONFAIL SAY("CRITICAL: Payout reached without a winner. Attacker bypassed the game!");

CHECK FOREACH $r1: MoneyTransfer FROM SmartContract
    NOT EXISTS $r2: MoneyTransfer FROM SmartContract
        ( 
            ($r1 BEFORE $r2) AND 
            NOT EXISTS $start: StartGame FROM SmartContract 
                ( ($r1 BEFORE $start) AND ($start BEFORE $r2) ) 
        )
ONFAIL SAY("REENTRANCY VULNERABILITY: Multiple MoneyTransfer events detected in one game.");

CHECK FOREACH $o: OperatorReceivesPayout FROM Operator
    ( #PlayerReceivesPayout FROM Players == 0 )
ONFAIL SAY("CONFLICT RESOLUTION FAILED: Both Operator and Player received a payout.");

CHECK FOREACH $dw: DetermineWinner FROM SmartContract
    EXISTS $mt: MoneyTransfer FROM SmartContract
        ( $dw BEFORE $mt )
ONFAIL SAY("DOS VULNERABILITY: Contract locked after resolving the game, preventing payment.");


/* ==================================================================== */
/* 5. GLOBAL VIEWS                                                      */
/* ==================================================================== */

GLOBAL
SHOW ACTIVITY DIAGRAM SmartContract;
SHOW ACTIVITY DIAGRAM Operator;
SHOW ACTIVITY DIAGRAM Players;
SHOW ACTIVITY DIAGRAM Attacker;