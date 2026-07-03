package daikon.inv.binary.twoSequence;

import daikon.*;
import daikon.inv.*;
import java.util.logging.Logger;
import org.checkerframework.checker.interning.qual.Interned;
import org.checkerframework.checker.lock.qual.GuardSatisfied;
import org.checkerframework.dataflow.qual.Pure;
import org.checkerframework.dataflow.qual.SideEffectFree;
import org.plumelib.util.Intern;
import typequals.prototype.qual.NonPrototype;
import typequals.prototype.qual.Prototype;

public class ReverseFloatNegation extends TwoSequenceFloat {
    static final long serialVersionUID = 20240102L;

    public static final Logger debug =
            Logger.getLogger("daikon.inv.binary.twoSequence.ReverseFloatNegation");

    public static boolean dkconfig_enabled = Invariant.invariantEnabledDefault;

    protected ReverseFloatNegation(PptSlice ppt) {
        super(ppt);
    }

    protected @Prototype ReverseFloatNegation() {
        super();
    }

    private static @Prototype ReverseFloatNegation proto = new @Prototype ReverseFloatNegation();


    public static @Prototype ReverseFloatNegation get_proto() {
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


        if (!vis[0].aux.hasOrder() || !vis[1].aux.hasOrder()) {
            return false;
        }

        return true;
    }

    @Override
    public ReverseFloatNegation instantiate_dyn(@Prototype ReverseFloatNegation this, PptSlice slice) {
        return new ReverseFloatNegation(slice);
    }

    @Override
    protected Invariant resurrect_done_swapped() {

        return this;
    }

    @Override
    public String repr(@GuardSatisfied ReverseFloatNegation this) {
        return "ReverseFloatNegation" + varNames() + ": falsified=" + falsified;
    }

    @SideEffectFree
    @Override
    public String format_using(@GuardSatisfied ReverseFloatNegation this, OutputFormat format) {
        if (format.isJavaFamily()) {
            return format_java_family(format);
        }

        if (format == OutputFormat.DAIKON) {
            return format_daikon();
        }

        return format_unimplemented(format);
    }

    /**
     * Modified to print in the mathematical format: A[i] == -B[n-1-i]
     */
    public String format_daikon(@GuardSatisfied ReverseFloatNegation this) {
        String v1 = var1().name();
        String v2 = var2().name();

        // Remove trailing "[]" to prevent outputting "var[][i]"
        String v1_elem = v1.endsWith("[]") ? v1.substring(0, v1.length() - 2) : v1;
        String v2_elem = v2.endsWith("[]") ? v2.substring(0, v2.length() - 2) : v2;

        // We use "size(var)" to represent 'n' (length) which is standard in Daikon output.
        // v2 remains intact in size() to print like size(t1.result2[])
        return v1_elem + "[i] == -" + v2_elem + "[size(" + v2 + ")-1-i]";
    }

    public String format_java_family(@GuardSatisfied ReverseFloatNegation this, OutputFormat format) {
        return "daikon.Quant.isReverseNegation(" + var1().name_using(format)
                + ", " + var2().name_using(format) + ")";
    }

    @Override
    public InvariantStatus check_modified(double @Interned [] a1, double @Interned [] a2, int count) {
        // 1. Length check
        if (a1.length != a2.length) {
            return InvariantStatus.FALSIFIED;
        }

        int len = a1.length;
        // 2. Element-wise check with fuzzy comparison (essential for floats)
        for (int i = 0, j = len - 1; i < len; i++, j--) {

            if (!Global.fuzzy.eq(a1[i], -a2[j])) {
                return InvariantStatus.FALSIFIED;
            }
        }
        return InvariantStatus.NO_CHANGE;
    }

    @Override
    public InvariantStatus add_modified(double @Interned [] a1, double @Interned [] a2, int count) {
        return check_modified(a1, a2, count);
    }

    @Override
    protected double computeConfidence() {
        return Invariant.CONFIDENCE_JUSTIFIED;
    }

    @Pure
    @Override
    public boolean isSameFormula(Invariant other) {
        assert other instanceof ReverseFloatNegation;
        return true;
    }
}