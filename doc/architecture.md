# Mnemosyne Architecture

## 🏗 Overview
Mnemosyne is a micro-operating system where memory and storage are identical (Orthogonal Persistence).

### Modules
- **core/**: System initialization & lifecycle
- **persistence/**: Memory-mapped storage (Chronicle Queue/LMDB logic)
- **stm/**: Distributed Software Transactional Memory
- **consensus/**: Raft consensus implementation
- **repl/**: Interactive shell ("Git for RAM" interface)
- **visualizer/**: Terminal UI showing memory topology & branches

## 🔄 Coordination Protocol
- **Git as State Machine**: Agents work on feature branches. Agent Zeta maintains `main`.
- **Interface Contracts**: All agents use EDN. Public functions must have specs.
- **Daily Integration**: Integration tests every 4 hours.

## 🛡 Security Invariants
1. **Zero Dynamic Resolution**: No `eval` in persistence/consensus.
2. **Deterministic Serialization**: Reproducible builds.
3. **No Privilege Escalation**: Run as non-root.
4. **Immutable Audit Trail**: Append-only logs.
5. **Fail-Safe**: ACID compliance on power loss.
