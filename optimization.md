# Electrodynamics: optimization and measurement status

[README](README.md) · [Benchmark contribution guide](CONTRIBUTING.md)

## Current evidence

The native port compares equipped armor items directly rather than creating
temporary lists and eager item stacks during registration. Recipe templates defer
mutable item/fluid stack creation until gameplay. These are concrete source-level
allocation changes already present in the port, but no matched performance data
for these operations has been retained in this repository yet. Native inventory,
recipe, GUI, rendering, and persistence checks establish compatibility separately.

The next useful benchmark should measure the actual armor-check or recipe-template
operation with identical registry inputs and verify component-preserving results.
It must include the cost of template materialization where a real gameplay path
requires a mutable stack, rather than timing only the deferred constructor.

## Required comparison protocol

“Original” must be a compatible native baseline running the same workload as the
optimized implementation. Comparing a Minecraft 1.21.1 session against 26.1.2
would mix engine, loader, dependency, world, and port changes into one result.
Record the exact source revisions and artifact hashes for both sides.

Keep correctness checks outside timed loops. Warm both variants, alternate sample
order, and retain all measured samples. Use an observable sink to prevent dead-code
elimination in isolated microbenchmarks. Separate CPU time, wall time, newly
allocated bytes, retained heap, native/GPU memory, and network latency. Include
setup/teardown when those costs occur in the actual workload.

Publish raw CSV, benchmark/fixture source, sample and warmup counts, units, and a
plot of the real retained samples. Medians and interquartile ranges are useful;
error bars cannot be invented from a single aggregate. Record regressions and
cache-retention costs as clearly as improvements.

## Thread and lifecycle constraints

Keep entity, world, registry, inventory, and live renderer mutation on their owning
Minecraft threads. Parallel work is appropriate only for independent immutable
inputs with a clear publication boundary. A cache must have bounded retention or
an explicit lifecycle and must invalidate for reload/world unload as appropriate.
Never put thread-local scratch into a deferred frame or asynchronous callback.

## Privacy and publishing

Retain only measurement values, units, toolchain/game versions, source revisions,
and integrity hashes. Do not commit player identities, network addresses, machine
names, absolute workspace paths, credentials, or raw game/launcher logs. Preserve
original creator attribution and license notices. Until matched data exists,
compatibility status remains distinct from a performance claim.
