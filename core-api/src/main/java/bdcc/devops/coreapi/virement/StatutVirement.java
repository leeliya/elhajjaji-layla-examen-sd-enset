package bdcc.devops.coreapi.virement;

public enum StatutVirement {
    PENDING, EXECUTED, REJECTED, CANCELED;
    public boolean peutPasserA(StatutVirement cible) {
        return this == PENDING && cible != PENDING;
    }
}
