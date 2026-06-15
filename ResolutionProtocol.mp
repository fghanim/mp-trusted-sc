SCHEMA ResolutionProtocol

/* ==================================================================== */
/* 1. COMPOSITE EVENT DEFINITIONS & DECOMPOSITIONS                      */
/* ==================================================================== */

RevertAssets: External_Transfer Update_Internal_Balance;

/* We use Mediate as the natural start of the round for all actors */
Failed_Mediation: Mediate MediationFailed;
Final_Mediation:  Mediate ( ResolutionSuccess | (ResolutionFail RevertAssets) );

E1_Response: Mediate E1_ReceiveResolution ( E1_Agree | E1_Refuse );
E2_Response: Mediate E2_ReceiveResolution ( E2_Agree | E2_Refuse );

Timeout_State: Timeout ResolutionFail RevertAssets;

/* ==================================================================== */
/* 2. GRAMMAR & ACTORS                                                  */
/* ==================================================================== */

ROOT GeneralSC: (
  NormalOperation
  (* Transaction *)
  (SuccessfulCompletion | (DisputeDetected CallResolution))
);

ROOT ResolutionSC: (
  ResIdle
  [ ReceiveCase 
    (* <0..$$scope> Failed_Mediation *) 
/* The loop is broken by EITHER a final attempt OR a timeout */
    ( Final_Mediation | (Timeout_State) )  ]
)
BUILD {
    /* Limit the mediation loop to a maximum of 3 attempts */
    ENSURE #Mediate <= 3;
};

ROOT Entity1: (
  E1_Transact
  [ 
    (* <0..$$scope> E1_Response *) 
    ( E1_Response ( ResolutionSuccess | ResolutionFail )
    | ( Timeout ResolutionFail )
    )
  ]
);

ROOT Entity2: (
  E2_Transact
  [ 
    (* <0..$$scope> E2_Response *)
    ( E2_Response ( ResolutionSuccess | ResolutionFail ) 
    | ( Timeout ResolutionFail )
    )
  ]
);

ROOT Attacker: (
    (* Malicious_ResolveAttempt *)
);


/* ==================================================================== */
/* 3. EVENT SHARING & SYNCHRONIZATION BOUNDARIES                        */
/* ==================================================================== */

/* Mediate acts as the rigid lockstep synchronization pivot! */
Entity1, Entity2, ResolutionSC SHARE ALL ResolutionSuccess, ResolutionFail, Mediate;


/* ==================================================================== */
/* 4. BASE COORDINATIONS                                                */
/* ==================================================================== */

COORDINATE $a: Transaction FROM GeneralSC,
  $b: E1_Transact FROM Entity1,
  $c: E2_Transact FROM Entity2
DO
  ADD $a PRECEDES $b;
  ADD $a PRECEDES $c;
OD;

COORDINATE $a: CallResolution FROM GeneralSC,
  $b: ReceiveCase FROM ResolutionSC
DO
  ADD $a PRECEDES $b;
OD;


/* ==================================================================== */
/* 5. ROUND-BASED MEDIATION LOGIC                                       */
/* ==================================================================== */

COORDINATE $sc_round: (Failed_Mediation | Final_Mediation) FROM ResolutionSC,
           $e1_round: E1_Response FROM Entity1,
           $e2_round: E2_Response FROM Entity2
DO
    /* Business Logic for current specific round */
    ENSURE (#ResolutionSuccess FROM $sc_round > 0) <-> 
           (#E1_Agree FROM $e1_round > 0 AND #E2_Agree FROM $e2_round > 0);

    ENSURE ((#MediationFailed FROM $sc_round > 0) OR (#ResolutionFail FROM $sc_round > 0)) <-> 
           (#E1_Refuse FROM $e1_round > 0 OR #E2_Refuse FROM $e2_round > 0);

    COORDINATE $outcome: (MediationFailed | ResolutionSuccess | ResolutionFail) FROM $sc_round DO
        COORDINATE $c1: (E1_Agree | E1_Refuse) FROM $e1_round DO
            ADD $c1 PRECEDES $outcome;
        OD;
        COORDINATE $c2: (E2_Agree | E2_Refuse) FROM $e2_round DO
            ADD $c2 PRECEDES $outcome;
        OD;
    OD;
OD;


/* ==================================================================== */
/* 6. SMART CONTRACT SECURITY AUDIT (CHECKS)                            */
/* ==================================================================== */

/* Check 1: DoS / Deadlock Check */
CHECK FOREACH $dispute: DisputeDetected FROM GeneralSC
    EXISTS $terminal_state: (ResolutionSuccess | RevertAssets) FROM ResolutionSC
        ( $dispute BEFORE $terminal_state )
ONFAIL SAY("VULNERABILITY: DoS Deadlock! " "Dispute detected, but no resolution reached.");

/* Check 2: Privilege Escalation (Access Control) Check */
CHECK FOREACH $fail: ResolutionFail FROM ResolutionSC
    NOT EXISTS $attack: Malicious_ResolveAttempt FROM Attacker
        ( $attack PRECEDES $fail )
ONFAIL SAY("VULNERABILITY: Privilege Escalation! " "Attacker forced a ResolutionFail.");

/* Check 3: Reentrancy Check */
CHECK FOREACH $first_transfer: External_Transfer FROM ResolutionSC
    NOT EXISTS $second_transfer: External_Transfer FROM ResolutionSC,
               $update_state: Update_Internal_Balance FROM ResolutionSC
    (
        $first_transfer BEFORE $update_state AND
        $first_transfer BEFORE $second_transfer AND
        $second_transfer BEFORE $update_state
    )
ONFAIL SAY("CRITICAL VULNERABILITY: Reentrancy! " "Multiple transfers before state update.");


ENSURE NOT (#RevertAssets > 0 AND #ResolutionSuccess > 0);


/* ==================================================================== */
/* 7. GLOBAL VIEWS                                                      */
/* ==================================================================== */
GLOBAL
SHOW ACTIVITY DIAGRAM GeneralSC;
SHOW ACTIVITY DIAGRAM ResolutionSC;
SHOW ACTIVITY DIAGRAM Entity1;
SHOW ACTIVITY DIAGRAM Entity2;
SHOW ACTIVITY DIAGRAM Attacker;