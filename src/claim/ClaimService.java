package claim;
import java.util.ArrayList;
import java.util.List;

public class ClaimService {

    private List<ClaimRequest> claims = new ArrayList<>();

    public void submitClaim(ClaimRequest claim) {
        if (claim == null) {
            throw new IllegalArgumentException("Claim cannot be null.");
        }
        if (claim.getClaimId() == null || claim.getClaimId().trim().isEmpty()) {
            throw new IllegalArgumentException("Claim ID cannot be empty.");
        }

        for (ClaimRequest existingClaim : claims) {
            if (existingClaim.getClaimId().equals(claim.getClaimId())) {
                throw new IllegalArgumentException("Claim ID already exists.");
            }
        }
        claims.add(claim);
        System.out.println("Claim submitted successfully!");
    }

    public void approveClaim(String claimId) {
        ClaimRequest claim = searchClaimById(claimId);
        if (claim == null) {
            throw new IllegalArgumentException("Claim not found.");
        }

        if (claim.getStatus() != ClaimStatus.PENDING) {
            throw new IllegalStateException("Claim has already been processed.");
        }
        claim.setStatus(ClaimStatus.APPROVED);
        System.out.println("Claim approved successfully!");
    }

    public void rejectClaim(String claimId) {
        ClaimRequest claim = searchClaimById(claimId);
        if (claim == null) {
            throw new IllegalArgumentException("Claim not found.");
        }

        if (claim.getStatus() != ClaimStatus.PENDING) {
            throw new IllegalStateException("Claim has already been processed.");
        }
        claim.setStatus(ClaimStatus.REJECTED);
        System.out.println("Claim rejected successfully!");
    }

    public List<ClaimRequest> viewAllClaims() {
        if (claims.isEmpty()) {
            System.out.println("No claims available.");
        }
        return new ArrayList<>(claims);
    }

    public ClaimRequest searchClaimById(String claimId) {
        if (claimId == null || claimId.trim().isEmpty()) {
            throw new IllegalArgumentException("Claim ID cannot be empty.");
        }

        for (ClaimRequest claim : claims) {
            if (claim.getClaimId().equalsIgnoreCase(claimId)) {
                return claim;
            }
        }
        return null;
    }
}