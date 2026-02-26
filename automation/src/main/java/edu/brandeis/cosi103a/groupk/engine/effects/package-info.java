/**
 * Action card effect implementations for the ATG engine.
 *
 * <p>This subpackage uses the Strategy pattern: each action card type
 * ({@code CODE_REVIEW}, {@code EVERGREEN_TEST}, {@code REFACTOR}) has a
 * dedicated effect class that encapsulates its behavior. The
 * {@link edu.brandeis.cosi103a.groupk.engine.effects.CardEffectHandler}
 * registry dispatches to the correct implementation at runtime.</p>
 */
package edu.brandeis.cosi103a.groupk.engine.effects;
