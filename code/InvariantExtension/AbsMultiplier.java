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


public class AbsMultiplier extends ThreeScalar {
    static final long serialVersionUID = 20231026L;

    public static boolean dkconfig_enabled = Invariant.invariantEnabledDefault;

    @Unused(when=Prototype.class)
    private int values_seen = 0;

    private static final int MIN_SAMPLES = 3;

    protected AbsMultiplier(PptSlice ppt) {
        super(ppt);
    }

    protected @Prototype AbsMultiplier() {
        super();
    }

    private static @Prototype AbsMultiplier proto = new @Prototype AbsMultiplier();

    public static @Prototype AbsMultiplier get_proto() {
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
        // Ensure all three variables are integer types
        return vis[0].file_rep_type.isIntegral()
                && vis[1].file_rep_type.isIntegral()
                && vis[2].file_rep_type.isIntegral();
    }

    @Override
    public AbsMultiplier instantiate_dyn(@Prototype AbsMultiplier this, PptSlice slice) {
        return new AbsMultiplier(slice);
    }

    @Override
    public InvariantStatus add_modified(long v1, long v2, long v3, int count) {
        if (check_modified(v1, v2, v3, count) == InvariantStatus.FALSIFIED) {
            return InvariantStatus.FALSIFIED;
        }

        values_seen += count;
        return InvariantStatus.NO_CHANGE;
    }

    @Override
    public InvariantStatus check_modified(long v1, long v2, long v3, int count) {
        // v1 represents 'm', v2 represents 'Os', v3 represents 'Of'
        // Formula: |m| * Os == Of
        long m_abs = Math.abs(v1);

        if (m_abs * v2 == v3) {
            return InvariantStatus.NO_CHANGE;
        }

        return InvariantStatus.FALSIFIED;
    }

    @SideEffectFree
    @Override
    public String format_using(@GuardSatisfied AbsMultiplier this, OutputFormat format) {
        String m  = var1().name_using(format);
        String Os = var2().name_using(format);
        String Of = var3().name_using(format);

        StringBuilder sb = new StringBuilder();
        sb.append("|").append(m).append("| * ").append(Os).append(" == ").append(Of);

        return sb.toString();
    }

    @Override
    public double computeConfidence() {
        if (values_seen < MIN_SAMPLES) {
            return Invariant.CONFIDENCE_UNJUSTIFIED;
        }
        return Invariant.CONFIDENCE_JUSTIFIED;
    }

    @Override
    public @Nullable AbsMultiplier merge(List<Invariant> invs, PptSlice parent_ppt) {
        AbsMultiplier result = (AbsMultiplier) invs.get(0).clone();

        for (int i = 1; i < invs.size(); i++) {
            AbsMultiplier other = (AbsMultiplier) invs.get(i);
            // We just need to accumulate the sample size as there are no internal constants
            result.values_seen += other.values_seen;
        }

        return result;
    }

    @Override
    protected Invariant resurrect_done(int[] permutation) {

        if (permutation[0] == 0 && permutation[1] == 1 && permutation[2] == 2) {
            return this;
        }

        return null;
    }

    @Pure
    @Override
    public boolean isSameFormula(Invariant other) {

        return other instanceof AbsMultiplier;
    }

    @Pure
    @Override
    public boolean isExclusiveFormula(Invariant other) {
        // Same as above, there are no conflicting states between two instances.
        return false;
    }

    @Pure
    @Override
    public @Nullable DiscardInfo isObviousDynamically(VarInfo[] vis) {
        DiscardInfo super_result = super.isObviousDynamically(vis);
        if (super_result != null) {
            return super_result;
        }

        VarInfo m_var = vis[0];
        VarInfo os_var = vis[1];

        if (m_var.is_static_constant || ppt.parent.is_constant(m_var)) {
            return new DiscardInfo(this, DiscardCode.obvious,
                    "When m is constant, the formula is covered by LinearBinary");
        }

        if (os_var.is_static_constant || ppt.parent.is_constant(os_var)) {
            return new DiscardInfo(this, DiscardCode.obvious,
                    "When Os is constant, the formula is covered by LinearBinary");
        }

        return null;
    }
}