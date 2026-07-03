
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

public final class StringLengthGreaterEqual extends TwoString {

    static final long serialVersionUID = 20240628L;

    public static boolean dkconfig_enabled = Invariant.invariantEnabledDefault;

    StringLengthGreaterEqual(PptSlice ppt) {
        super(ppt);
    }

    @Prototype
    StringLengthGreaterEqual() {
        super();
    }

    private static @Prototype StringLengthGreaterEqual proto = new @Prototype StringLengthGreaterEqual();

    public static @Prototype StringLengthGreaterEqual get_proto() {
        return proto;
    }

    @Override
    public boolean enabled() {
        return dkconfig_enabled;
    }

    @Override
    protected StringLengthGreaterEqual instantiate_dyn(
            @Prototype StringLengthGreaterEqual this, PptSlice slice) {
        return new StringLengthGreaterEqual(slice);
    }

    /** The converse of x >= y is y >= x, which is x <= y. */
    @Override
    protected Invariant resurrect_done_swapped() {
        return new StringLengthLessEqual(ppt);
    }

    @Override
    public String repr(@GuardSatisfied StringLengthGreaterEqual this) {
        return "StringLengthGreaterEqual " + varNames();
    }

    @Override
    public InvariantStatus check_modified(@Interned String v1, @Interned String v2, int count) {
        if (v1 == null || v2 == null) {
            return InvariantStatus.NO_CHANGE;
        }
        if (!(v1.length() >= v2.length())) {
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
            return var1name + ".length() >= " + var2name + ".length()";
        }
        if (format == OutputFormat.CSHARPCONTRACT) {
            return var1name + ".Length >= " + var2name + ".Length";
        }
        return "length(" + var1name + ") >= length(" + var2name + ")";
    }

    /** The suppressions for this invariant. */
    private static @Nullable NISuppressionSet suppressions = null;

    @Pure
    @Override
    public @Nullable NISuppressionSet get_ni_suppressions() {
        if (suppressions == null) {
            NISuppressee suppressee = new NISuppressee(StringLengthGreaterEqual.class, 2);

            // Define the invariants that are stronger than this one
            NISuppressor v1_eq_v2 = new NISuppressor(0, 1, StringLengthEqual.class);
            NISuppressor v1_gt_v2 = new NISuppressor(0, 1, StringLengthGreaterThan.class);

            suppressions =
                    new NISuppressionSet(
                            new NISuppression[] {
                                    // len(v1) == len(v2) => len(v1) >= len(v2)
                                    new NISuppression(v1_eq_v2, suppressee),
                                    // len(v1) > len(v2) => len(v1) >= len(v2)
                                    new NISuppression(v1_gt_v2, suppressee),
                            });
        }
        return suppressions;
    }
}