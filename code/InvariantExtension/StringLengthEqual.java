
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

public final class StringLengthEqual extends TwoString {

    static final long serialVersionUID = 20240628L;


    public static boolean dkconfig_enabled = Invariant.invariantEnabledDefault;



    StringLengthEqual(PptSlice ppt) {
        super(ppt);
    }

    /** The prototype constructor. */
    @Prototype
    StringLengthEqual() {
        super();
    }

    // A single prototype instance of the invariant
    private static @Prototype StringLengthEqual proto = new @Prototype StringLengthEqual();

    public static @Prototype StringLengthEqual get_proto() {
        return proto;
    }

    // Javadoc inherited from Invariant
    @Override
    public boolean enabled() {
        return dkconfig_enabled;
    }

    // Javadoc inherited from Invariant
    @Override
    protected StringLengthEqual instantiate_dyn(@Prototype StringLengthEqual this, PptSlice slice) {
        return new StringLengthEqual(slice);
    }


    @Pure
    @Override
    public boolean is_symmetric() {
        return true;
    }

    /** Returns the standard Daikon representation of this invariant. */
    @Override
    public String repr(@GuardSatisfied StringLengthEqual this) {
        return "StringLengthEqual " + varNames();
    }


    @Override
    public InvariantStatus check_modified(@Interned String v1, @Interned String v2, int count) {
        if (v1 == null || v2 == null) {
            return InvariantStatus.NO_CHANGE;
        }

        if (v1.length() != v2.length()) {
            return InvariantStatus.FALSIFIED;
        }
        return InvariantStatus.NO_CHANGE;
    }

    /**
     * Returns a string representation of the invariant.
     *
     * @param format the output format to use
     * @return a string representation of the invariant
     */
    @SideEffectFree
    @Override
    public String format_using(OutputFormat format) {
        String var1name = var1().name_using(format);
        String var2name = var2().name_using(format);

        if (format.isJavaFamily()) {
            return var1name + ".length() == " + var2name + ".length()";
        }

        if (format == OutputFormat.CSHARPCONTRACT) {
            return var1name + ".Length == " + var2name + ".Length";
        }

        // Default Daikon textual format
        return "length(" + var1name + ") == length(" + var2name + ")";
    }

    @Pure
    @Override
    public @Nullable NISuppressionSet get_ni_suppressions() {
        return null;
    }
}