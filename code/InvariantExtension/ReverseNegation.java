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


public class ReverseNegation extends TwoSequence {
    static final long serialVersionUID = 20240101L;

    public static final Logger debug =
            Logger.getLogger("daikon.inv.binary.twoSequence.ReverseNegation");


    public static boolean dkconfig_enabled = Invariant.invariantEnabledDefault;

    protected ReverseNegation(PptSlice ppt) {
        super(ppt);
    }

    protected @Prototype ReverseNegation() {
        super();
    }

    private static @Prototype ReverseNegation proto = new @Prototype ReverseNegation();

    /** Returns the prototype invariant for ReverseNegation. */
    public static @Prototype ReverseNegation get_proto() {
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
    public ReverseNegation instantiate_dyn(@Prototype ReverseNegation this, PptSlice slice) {
        return new ReverseNegation(slice);
    }

    @Override
    protected Invariant resurrect_done_swapped() {

        return this;
    }

    @Override
    public String repr(@GuardSatisfied ReverseNegation this) {
        return "ReverseNegation" + varNames() + ": falsified=" + falsified;
    }

    @SideEffectFree
    @Override
    public String format_using(@GuardSatisfied ReverseNegation this, OutputFormat format) {
        if (format.isJavaFamily()) {
            return format_java_family(format);
        }

        if (format == OutputFormat.DAIKON) {
            return format_daikon();
        }


        return format_unimplemented(format);
    }

    public String format_daikon(@GuardSatisfied ReverseNegation this) {
        String name1 = var1().name().replace("[]", "");
        String name2 = var2().name().replace("[]", "");
        return name1 + "[i] == -" + name2 + "[size(" + name2 + ")-1-i]";
    }

    public String format_java_family(@GuardSatisfied ReverseNegation this, OutputFormat format) {
        String name1 = var1().name_using(format).replace("[]", "");
        String name2 = var2().name_using(format).replace("[]", "");
        return name1 + "[i] == -" + name2 + "[size(" + name2 + ")-1-i]";
    }

    @Override
    public InvariantStatus check_modified(long @Interned [] a1, long @Interned [] a2, int count) {
        // 1. Length check: Must be equal length
        if (a1.length != a2.length) {
            return InvariantStatus.FALSIFIED;
        }

        int len = a1.length;

        for (int i = 0, j = len - 1; i < len; i++, j--) {

            if (a1[i] != -a2[j]) {
                return InvariantStatus.FALSIFIED;
            }
        }
        return InvariantStatus.NO_CHANGE;
    }

    @Override
    public InvariantStatus add_modified(long @Interned [] a1, long @Interned [] a2, int count) {
        return check_modified(a1, a2, count);
    }

    @Override
    protected double computeConfidence() {
        return Invariant.CONFIDENCE_JUSTIFIED;
    }

    @Pure
    @Override
    public boolean isSameFormula(Invariant other) {
        assert other instanceof ReverseNegation;
        return true;
    }
}