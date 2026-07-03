
package daikon.inv.binary.twoString;

import daikon.PptSlice;
import daikon.VarInfo;
import daikon.inv.Invariant;
import daikon.inv.InvariantStatus;
import daikon.inv.OutputFormat;
import daikon.suppress.NISuppressionSet;
import org.checkerframework.checker.interning.qual.Interned;
import org.checkerframework.checker.lock.qual.GuardSatisfied;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.dataflow.qual.Pure;
import org.checkerframework.dataflow.qual.SideEffectFree;
import typequals.prototype.qual.NonPrototype;
import typequals.prototype.qual.Prototype;

public final class StringLengthLessThan extends TwoString {

    static final long serialVersionUID = 20240628L;

    public static boolean dkconfig_enabled = Invariant.invariantEnabledDefault;

    StringLengthLessThan(PptSlice ppt) {
        super(ppt);
    }

    @Prototype
    StringLengthLessThan() {
        super();
    }

    private static @Prototype StringLengthLessThan proto = new @Prototype StringLengthLessThan();

    public static @Prototype StringLengthLessThan get_proto() {
        return proto;
    }

    @Override
    public boolean enabled() {
        return dkconfig_enabled;
    }

    @Override
    protected StringLengthLessThan instantiate_dyn(
            @Prototype StringLengthLessThan this, PptSlice slice) {
        return new StringLengthLessThan(slice);
    }

    /** The converse of x < y is y < x, which is the same as x > y. */
    @Override
    protected Invariant resurrect_done_swapped() {
        return new StringLengthGreaterThan(ppt);
    }

    @Override
    public String repr(@GuardSatisfied StringLengthLessThan this) {
        return "StringLengthLessThan " + varNames();
    }

    @Override
    public InvariantStatus check_modified(@Interned String v1, @Interned String v2, int count) {
        if (v1 == null || v2 == null) {
            return InvariantStatus.NO_CHANGE;
        }
        if (!(v1.length() < v2.length())) {
            return InvariantStatus.FALSIFIED;
        }
        return InvariantStatus.NO_CHANGE;
    }

    @SideEffectFree
    @Override
    public String format_using(OutputFormat format) {
        String var1name = var1().name_using(format);
        String var2name = var2().name_using(format);

        if (format.isJavaFamily()) {
            return var1name + ".length() < " + var2name + ".length()";
        }
        if (format == OutputFormat.CSHARPCONTRACT) {
            return var1name + ".Length < " + var2name + ".Length";
        }
        return "length(" + var1name + ") < length(" + var2name + ")";
    }

    @Pure
    @Override
    public @Nullable NISuppressionSet get_ni_suppressions() {
        return null;
    }
}