package daikon.inv.ternary.threeScalar;

import daikon.*;
import daikon.inv.*;
import daikon.inv.binary.twoScalar.*;
import daikon.inv.unary.scalar.*;
import java.util.*;
import org.checkerframework.checker.lock.qual.GuardSatisfied;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.dataflow.qual.Pure;
import org.checkerframework.dataflow.qual.SideEffectFree;
import org.checkerframework.framework.qual.Unused;
import typequals.prototype.qual.NonPrototype;
import typequals.prototype.qual.Prototype;


public class LinearStride extends ThreeScalar {
    static final long serialVersionUID = 20231025L;

    public static boolean dkconfig_enabled = Invariant.invariantEnabledDefault;

    @Unused(when=Prototype.class)
    private long k = 0;

    @Unused(when=Prototype.class)
    private boolean valid_k = false;

    @Unused(when=Prototype.class)
    private int values_seen = 0;

    private static final int MIN_SAMPLES = 3;

    protected LinearStride(PptSlice ppt) {
        super(ppt);
    }

    protected @Prototype LinearStride() {
        super();
    }

    private static @Prototype LinearStride proto = new @Prototype LinearStride();

    public static @Prototype LinearStride get_proto() {
        return proto;
    }

    @Override
    public boolean enabled() {
        return dkconfig_enabled;
    }

    @Override
    public boolean instantiate_ok(VarInfo[] vis) {
        if (!valid_types(vis)) {
            return false;
        }
        return vis[0].file_rep_type.isIntegral()
                && vis[1].file_rep_type.isIntegral()
                && vis[2].file_rep_type.isIntegral();
    }

    @Override
    public LinearStride instantiate_dyn(@Prototype LinearStride this, PptSlice slice) {
        return new LinearStride(slice);
    }

    @Override
    public InvariantStatus add_modified(long v1, long v2, long v3, int count) {
        long diff = v3 - v1;

        if (v2 == 0) {
            if (diff != 0) {
                return InvariantStatus.FALSIFIED;
            }
            return InvariantStatus.NO_CHANGE;
        }

        if (diff % v2 != 0) {
            return InvariantStatus.FALSIFIED;
        }

        long current_k = diff / v2;

        if (!valid_k) {
            k = current_k;
            valid_k = true;
        } else {
            if (k != current_k) {
                return InvariantStatus.FALSIFIED;
            }
        }

        values_seen += count;
        return InvariantStatus.NO_CHANGE;
    }

    @Override
    public InvariantStatus check_modified(long v1, long v2, long v3, int count) {
        long diff = v3 - v1;
        if (v2 == 0) {
            if (diff != 0) return InvariantStatus.FALSIFIED;
            return InvariantStatus.NO_CHANGE;
        }
        if (diff % v2 != 0) return InvariantStatus.FALSIFIED;

        long current_k = diff / v2;
        if (valid_k && k != current_k) return InvariantStatus.FALSIFIED;

        return InvariantStatus.NO_CHANGE;
    }

    @SideEffectFree
    @Override
    public String format_using(@GuardSatisfied LinearStride this, OutputFormat format) {
        String Os = var1().name_using(format);
        String n  = var2().name_using(format);
        String Of = var3().name_using(format);

        StringBuilder sb = new StringBuilder();
        sb.append(Of).append(" == ").append(Os);

        if (k > 0) {
            sb.append(" + ").append(n);
            if (k != 1) {
                sb.append(" * ").append(k);
            }
        } else if (k < 0) {
            sb.append(" - ").append(n);
            if (k != -1) {
                sb.append(" * ").append(-k);
            }
        } else {
            // k == 0
        }

        return sb.toString();
    }

    @Override
    public double computeConfidence() {
        if (!valid_k) return Invariant.CONFIDENCE_UNJUSTIFIED;
        if (values_seen < MIN_SAMPLES) return Invariant.CONFIDENCE_UNJUSTIFIED;
        return Invariant.CONFIDENCE_JUSTIFIED;
    }

    @Override
    public @Nullable LinearStride merge(List<Invariant> invs, PptSlice parent_ppt) {
        LinearStride result = (LinearStride) invs.get(0).clone();

        for (int i = 1; i < invs.size(); i++) {
            LinearStride other = (LinearStride) invs.get(i);

            if (result.valid_k && other.valid_k) {
                if (result.k != other.k) {
                    return null;
                }
            }

            if (!result.valid_k && other.valid_k) {
                result.k = other.k;
                result.valid_k = true;
            }

            result.values_seen += other.values_seen;
        }

        return result;
    }

    // =========================================================================
    // Critical fix: implement resurrect_done method to handle variable permutation
    // =========================================================================

    @Override
    protected Invariant resurrect_done(int[] permutation) {

        if (permutation[0] == 0 && permutation[1] == 1 && permutation[2] == 2) {
            return this;
        }


        if (permutation[0] == 2 && permutation[1] == 1 && permutation[2] == 0) {
            LinearStride result = (LinearStride) this.clone();
            result.k = -this.k;
            return result;
        }

        return null;
    }

    @Pure
    @Override
    public boolean isSameFormula(Invariant other) {
        if (other instanceof LinearStride) {
            LinearStride o = (LinearStride) other;
            if (this.valid_k && o.valid_k) {
                return this.k == o.k;
            }
            if (!this.valid_k && !o.valid_k) {
                return true;
            }
        }
        return false;
    }

    @Pure
    @Override
    public boolean isExclusiveFormula(Invariant other) {
        if (other instanceof LinearStride) {
            LinearStride o = (LinearStride) other;
            if (this.valid_k && o.valid_k) {
                return this.k != o.k;
            }
        }
        return false;
    }

    @Pure
    @Override
    public @Nullable DiscardInfo isObviousDynamically(VarInfo[] vis) {
        DiscardInfo super_result = super.isObviousDynamically(vis);
        if (super_result != null) {
            return super_result;
        }

        if (valid_k && k == 0) {
            return new DiscardInfo(this, DiscardCode.obvious,
                    "When k=0, formula is Of==Os, covered by Equal invariant");
        }

        VarInfo n_var = vis[1];
        boolean isStatic = n_var.is_static_constant;
        boolean isDynamic = ppt.parent.is_constant(n_var);

        if (isStatic || isDynamic) {
            return new DiscardInfo(this, DiscardCode.obvious,
                    "When n is constant, covered by LinearBinary");
        }

        return null;
    }
}