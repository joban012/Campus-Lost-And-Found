package service;

import claim.ClaimRequest;
import claim.ClaimStatus;
import itemmodule.Item;
import itemmodule.ItemStatus;

import java.util.ArrayList;
import java.util.List;

public class ClaimService {

    private List<ClaimRequest> claims = new ArrayList<>();

    // Submit a new claim
    public void submitClaim(ClaimRequest claim) {

        if (claim == null) {
            throw new IllegalArgumentException("Claim cannot be null.");
        }

        if (claim.getClaimId() == null ||
                claim.getClaimId().trim().isEmpty()) {
            throw new IllegalArgumentException("Claim ID cannot be empty.");
        }

        if (claim.getClaimant() == null) {
            throw new IllegalArgumentException("Claimant cannot be null.");
        }

        if (claim.getItem() == null) {
            throw new IllegalArgumentException("Item cannot be null.");
        }

        if (claim.getDescription() == null ||
                claim.getDescription().trim().isEmpty()) {
            throw new IllegalArgumentException("Claim description cannot be empty.");
        }

        // Check duplicate claim ID
        for (ClaimRequest existing : claims) {
            if (existing.getClaimId().equals(claim.getClaimId())) {
                throw new IllegalArgumentException("Claim ID already exists.");
            }
        }

        claims.add(claim);

        System.out.println("Claim submitted successfully.");
    }

    // Approve a claim
    public void approveClaim(String claimId) {

        for (ClaimRequest claim : claims) {

            if (claim.getClaimId().equals(claimId)) {

                if (claim.getStatus() != ClaimStatus.PENDING) {
                    throw new IllegalStateException(
                            "Only pending claims can be approved.");
                }

                Item item = claim.getItem();

                if (item.getStatus() == ItemStatus.CLAIMED) {
                    throw new IllegalStateException(
                            "This item has already been claimed.");
                }

                claim.setStatus(ClaimStatus.APPROVED);
                item.setStatus(ItemStatus.CLAIMED);

                System.out.println("Claim approved successfully.");
                return;
            }
        }

        throw new IllegalArgumentException("Claim not found.");
    }

    // Reject a claim
    public void rejectClaim(String claimId) {

        for (ClaimRequest claim : claims) {

            if (claim.getClaimId().equals(claimId)) {

                if (claim.getStatus() != ClaimStatus.PENDING) {
                    throw new IllegalStateException(
                            "Only pending claims can be rejected.");
                }

                claim.setStatus(ClaimStatus.REJECTED);

                System.out.println("Claim rejected successfully.");
                return;
            }
        }

        throw new IllegalArgumentException("Claim not found.");
    }

    // View all claims
    public List<ClaimRequest> viewAllClaims() {
        return new ArrayList<>(claims);
    }

    // Search claim by ID
    public ClaimRequest searchClaimById(String claimId) {

        for (ClaimRequest claim : claims) {

            if (claim.getClaimId().equals(claimId)) {
                return claim;
            }
        }

        return null;
    }
}