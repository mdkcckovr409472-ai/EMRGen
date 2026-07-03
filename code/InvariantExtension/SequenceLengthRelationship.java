package daikon.inv.binary.twoSequence;

import daikon.*;
import daikon.inv.*;
import daikon.suppress.*;
import java.util.List;
import java.util.logging.Logger;
import org.checkerframework.checker.lock.qual.GuardSatisfied;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.dataflow.qual.Pure;
import org.checkerframework.dataflow.qual.SideEffectFree;
import typequals.prototype.qual.Prototype;

public class SequenceLengthRelationship extends TwoSequence {
    static final long serialVersionUID = 20240524L;

    public static final Logger debug =
            Logger.getLogger("daikon.inv.binary.twoSequence.SequenceLengthRelationship");

    public static boolean dkconfig_enabled = Invariant.invariantEnabledDefault;

    private enum RelationshipType {
        NONE_YET,
        EQUAL,
        VAR1_MULTIPLE_OF_VAR2,
        VAR2_MULTIPLE_OF_VAR1
    }

    private RelationshipType detectedRelationship = RelationshipType.NONE_YET;
    private int multiplier = 1;

    protected SequenceLengthRelationship(PptSlice ppt) {
        super(ppt);
    }

    protected @Prototype SequenceLengthRelationship() {
        super();
    }

    private static @Prototype SequenceLengthRelationship proto = new @Prototype SequenceLengthRelationship();

    public static @Prototype SequenceLengthRelationship get_proto() {
        return proto;
    }

    @Override
    public boolean enabled() {
        return dkconfig_enabled;
    }

    @Override
    public boolean instantiate_ok(VarInfo[] vis) {
        if (!super.instantiate_ok(vis)) {
            return false;
        }

        if (!(vis[0].type.isArray() && vis[0].type.baseIsIntegral())) {
            return false;
        }
        if (!(vis[1].type.isArray() && vis[1].type.baseIsIntegral())) {
            return false;
        }
        return true;
    }

    @Override
    protected SequenceLengthRelationship instantiate_dyn(
            @Prototype SequenceLengthRelationship this, PptSlice slice) {
        return new SequenceLengthRelationship(slice);
    }

    @Override
    public String repr(@GuardSatisfied SequenceLengthRelationship this) {
        return "SequenceLengthRelationship("
                + var1().name()
                + ", "
                + var2().name()
                + "): detected="
                + detectedRelationship
                + (detectedRelationship == RelationshipType.VAR1_MULTIPLE_OF_VAR2
                || detectedRelationship == RelationshipType.VAR2_MULTIPLE_OF_VAR1
                ? ", k=" + multiplier
                : "")
                + ", falsified="
                + falsified;
    }

    @SideEffectFree
    @Override
    public String format_using(@GuardSatisfied SequenceLengthRelationship this, OutputFormat format) {
        String v1_name = var1().name_using(format);
        String v2_name = var2().name_using(format);

        String v1_length, v2_length;
        if (format.isJavaFamily()) {
            v1_length = v1_name + ".length";
            v2_length = v2_name + ".length";
        } else { // Placeholder for C/C++ or other languages
            v1_length = "size(" + v1_name + ")";
            v2_length = "size(" + v2_name + ")";
        }


        switch (detectedRelationship) {
            case EQUAL:
                return v1_length + " == " + v2_length;
            case VAR1_MULTIPLE_OF_VAR2:
                return v1_length + " == " + multiplier + " * " + v2_length;
            case VAR2_MULTIPLE_OF_VAR1:
                return v2_length + " == " + multiplier + " * " + v1_length;
            case NONE_YET:
                if (this.isWorthPrinting()) {
                    return "SequenceLengthRelationship(" + v1_name + ", " + v2_name + "): No relationship established yet but has samples";
                } else {
                    return "SequenceLengthRelationship: In progress or falsified";
                }
            default:
                return format_unimplemented(format);
        }
    }


    @Override
    public InvariantStatus check_modified(long[] seq1, long[] seq2, int count) {
        int len1 = seq1.length;
        int len2 = seq2.length;

        if (detectedRelationship == RelationshipType.NONE_YET) {
            // First time seeing data for this invariant instance, try to determine relationship
            if (len1 == len2) {
                detectedRelationship = RelationshipType.EQUAL;
                multiplier = 1;
            } else if (len2 > 0 && len1 > 0 && len1 % len2 == 0) { // len1 is a multiple of len2
                int k = len1 / len2;
                if (k <= 0) return InvariantStatus.FALSIFIED; // k must be positive
                detectedRelationship = RelationshipType.VAR1_MULTIPLE_OF_VAR2;
                multiplier = k;
            } else if (len1 > 0 && len2 > 0 && len2 % len1 == 0) { // len2 is a multiple of len1
                int k = len2 / len1;
                if (k <= 0) return InvariantStatus.FALSIFIED; // k must be positive
                detectedRelationship = RelationshipType.VAR2_MULTIPLE_OF_VAR1;
                multiplier = k;
            } else if (len1 == 0 && len2 ==0) { // Both empty, consider them equal length
                detectedRelationship = RelationshipType.EQUAL;
                multiplier = 1;
            }
            else {
                return InvariantStatus.FALSIFIED;
            }
            return InvariantStatus.NO_CHANGE;
        }

        // Relationship already detected, verify it still holds
        boolean current_match = false;
        switch (detectedRelationship) {
            case EQUAL:
                current_match = (len1 == len2);
                break;
            case VAR1_MULTIPLE_OF_VAR2:
                if (len2 == 0) current_match = (len1 == 0); // N*0 = 0
                else current_match = (len1 == multiplier * len2);
                break;
            case VAR2_MULTIPLE_OF_VAR1:
                if (len1 == 0) current_match = (len2 == 0); // N*0 = 0
                else current_match = (len2 == multiplier * len1);
                break;
            default:
                return InvariantStatus.FALSIFIED;
        }

        if (!current_match) {
            return InvariantStatus.FALSIFIED;
        }
        return InvariantStatus.NO_CHANGE;
    }

    @Override
    public InvariantStatus add_modified(long[] seq1, long[] seq2, int count) {
        return check_modified(seq1, seq2, count);
    }

    @Override
    protected double computeConfidence() {
        if (ppt.num_samples() == 0 || detectedRelationship == RelationshipType.NONE_YET) {
            return Invariant.CONFIDENCE_UNJUSTIFIED;
        }
        if (detectedRelationship == RelationshipType.EQUAL) {
            return Invariant.CONFIDENCE_JUSTIFIED; // Equality is a strong claim
        }
        return 1 - Math.pow(.5, ppt.num_samples());
    }

    @Pure
    @Override
    public boolean isSameFormula(Invariant other) {
        if (!(other instanceof SequenceLengthRelationship)) {
            return false;
        }
        SequenceLengthRelationship o = (SequenceLengthRelationship) other;
        return (this.detectedRelationship == o.detectedRelationship)
                && (this.multiplier == o.multiplier);
    }


    @Override
    public @Nullable Invariant merge(List<Invariant> invs, PptSlice ppt) {
        SequenceLengthRelationship merged_inv = (SequenceLengthRelationship) super.merge(invs, ppt);
        if (merged_inv == null) {
            return null;
        }

        if (invs.isEmpty()) {
            return merged_inv;
        }

        SequenceLengthRelationship first_inv = null;
        for (Invariant inv : invs) {
            if (inv instanceof SequenceLengthRelationship) {
                first_inv = (SequenceLengthRelationship) inv;
                if (first_inv.detectedRelationship != RelationshipType.NONE_YET && !first_inv.is_false()) {
                    break; // Found a good starting point
                }
            }
        }
        if (first_inv == null && !invs.isEmpty()) { // Fallback if all are NONE_YET or falsified initially
            first_inv = (SequenceLengthRelationship) invs.get(0);
        }


        // Initialize merged_inv's state based on the first valid invariant found, or default
        if (first_inv != null && !first_inv.is_false()) {
            merged_inv.detectedRelationship = first_inv.detectedRelationship;
            merged_inv.multiplier = first_inv.multiplier;
        } else { // All are falsified or none_yet and the first one picked was such
            merged_inv.detectedRelationship = RelationshipType.NONE_YET;
            merged_inv.multiplier = 1; // Default multiplier
        }


        for (Invariant inv_generic : invs) {
            if (!(inv_generic instanceof SequenceLengthRelationship)) {
                // This should ideally not happen if merge is called on a list of same-typed invariants
                merged_inv.falsify(); // Or throw an error
                if (logOn()) log("Merge error: unexpected invariant type " + inv_generic.getClass());
                return merged_inv;
            }
            SequenceLengthRelationship current_inv = (SequenceLengthRelationship) inv_generic;

            if (current_inv.is_false()) {
                continue;
            }

            if (current_inv.detectedRelationship == RelationshipType.NONE_YET) {
                continue;
            }
            if (merged_inv.detectedRelationship == RelationshipType.NONE_YET) {
                merged_inv.detectedRelationship = current_inv.detectedRelationship;
                merged_inv.multiplier = current_inv.multiplier;
            } else {
                if (merged_inv.detectedRelationship != current_inv.detectedRelationship
                        || merged_inv.multiplier != current_inv.multiplier) {
                    merged_inv.falsify(); // Conflict
                    if (logOn()) {
                        log("Merge conflict: merged_state="
                                + merged_inv.detectedRelationship
                                + ", k="
                                + merged_inv.multiplier
                                + " vs current_state="
                                + current_inv.detectedRelationship
                                + ", k="
                                + current_inv.multiplier);
                    }
                    break;
                }
            }
        }
        return merged_inv;
    }

}