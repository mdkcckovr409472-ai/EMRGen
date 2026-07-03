
package daikon.inv.binary.twoString;

import daikon.PptSlice;
import daikon.VarInfo;
import daikon.inv.Invariant;
import daikon.inv.InvariantStatus;
import daikon.inv.OutputFormat;
import daikon.suppress.NISuppression;
import daikon.suppress.NISuppressionSet;
import daikon.suppress.NISuppressee;
import daikon.suppress.NISuppressor;
import org.checkerframework.checker.interning.qual.Interned;
import org.checkerframework.checker.lock.qual.GuardSatisfied;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.dataflow.qual.Pure;
import org.checkerframework.dataflow.qual.SideEffectFree;
import typequals.prototype.qual.NonPrototype;
import typequals.prototype.qual.Prototype;


public final class StringLengthGreaterThan extends TwoString {

    static final long serialVersionUID = 20240628L;
    public static boolean dkconfig_enabled = Invariant.invariantEnabledDefault;

    StringLengthGreaterThan(PptSlice ppt) {
        super(ppt);
    }

    /** The prototype constructor. */
    @Prototype
    StringLengthGreaterThan() {
        super();
    }

    private static @Prototype StringLengthGreaterThan proto = new @Prototype StringLengthGreaterThan();

    public static @Prototype StringLengthGreaterThan get_proto() {
        return proto;
    }

    @Override
    public boolean enabled() {
        return dkconfig_enabled;
    }

    @Override
    protected StringLengthGreaterThan instantiate_dyn(
            @Prototype StringLengthGreaterThan this, PptSlice slice) {
        return new StringLengthGreaterThan(slice);
    }


    protected Invariant resurrect_done_swapped() {
        return new StringLengthLessThan(ppt);
    }

    /** Returns the standard Daikon representation of this invariant. */
    @Override
    public String repr(@GuardSatisfied StringLengthGreaterThan this) {
        return "StringLengthGreaterThan " + varNames();
    }


    @Override
    public InvariantStatus check_modified(@Interned String v1, @Interned String v2, int count) {
        if (v1 == null || v2 == null) {
            return InvariantStatus.NO_CHANGE;
        }

        if (!(v1.length() > v2.length())) {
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
            return var1name + ".length() > " + var2name + ".length()";
        }

        if (format == OutputFormat.CSHARPCONTRACT) {
            return var1name + ".Length > " + var2name + ".Length";
        }

        // Default Daikon textual format
        return "length(" + var1name + ") > length(" + var2name + ")";
    }

    @Pure
    @Override
    public @Nullable NISuppressionSet get_ni_suppressions() {
        return null;
    }
}