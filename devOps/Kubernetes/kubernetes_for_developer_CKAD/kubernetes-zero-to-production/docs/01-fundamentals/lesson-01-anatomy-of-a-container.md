
---
title: Lesson 01 - The Anatomy of a Container
module: 01 Fundamentals
lesson: 1
status: Complete
tags: [kubernetes, containers, namespaces, cgroups, linux, docker]
---

# Lesson 01 - The Anatomy of a Container (Namespaces and cgroups)

## Table of Contents

- [Learning Objectives](#learning-objectives)
- [Prerequisites](#prerequisites)
- [Real-world Motivation](#real-world-motivation)
- [Core Concepts](#core-concepts)
- [Architecture](#architecture)
- [ASCII Diagrams](#ascii-diagrams)
- [Standalone Diagrams](#standalone-diagrams)
- [Hands-on](#hands-on)
- [Commands](#commands)
- [YAML Explanation](#yaml-explanation)
- [Production Notes](#production-notes)
- [Best Practices](#best-practices)
- [Common Mistakes](#common-mistakes)
- [Troubleshooting](#troubleshooting)
- [Interview Questions](#interview-questions)
- [Scenario Questions](#scenario-questions)
- [Quiz](#quiz)
- [Revision](#revision)
- [Cheat Sheet](#cheat-sheet)
- [References](#references)
- [Related Lessons](#related-lessons)
- [Coming Next](#coming-next)

---

## Learning Objectives

By the end of this lesson you will be able to:

- Explain what a container actually is at the Linux kernel level, not just "a box that runs apps".
- Distinguish between Linux **Namespaces** (what a process can *see*) and **cgroups** (what a process can *use*).
- Compare containers with Virtual Machines and explain the shared-kernel model.
- Describe how Kubernetes, the Container Runtime Interface (CRI), and the Linux kernel work together to run a container.
- Create, inspect, and clean up a container with Docker to prove namespaces and cgroups are real.
- Explain common production signals such as `OOMKilled` (exit code 137).

This is the conceptual foundation for every later lesson. If you master this now, debugging production incidents later becomes dramatically easier.

## Prerequisites

- A Linux machine (Ubuntu preferred) or a terminal.
- Basic terminal comfort: running commands and reading output.
- Docker installed for the hands-on section. If Docker is not available, the concepts still apply and the commands can be run on a Linux host without it (with slightly different output).
- No prior Kubernetes knowledge is required. This lesson starts from first principles.

### Installing Docker

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
# Ubuntu/Debian
sudo apt-get update
sudo apt-get install -y docker.io
sudo usermod -aG docker $USER
# Log out and back in for group changes to take effect

# Verify
docker --version
```

</div>


### Optional: Setting Up kind for Later Lessons

As you progress through this curriculum, you will need a Kubernetes cluster. Install kind now so you are ready:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
# Linux (amd64)
curl -Lo ./kind https://kind.sigs.k8s.io/dl/v0.23.0/kind-linux-amd64
chmod +x ./kind
sudo mv ./kind /usr/local/bin/kind

# Create a cluster
kind create cluster --name learning

# Verify
kubectl cluster-info --context kind-learning
kubectl get nodes
```

</div>


Clean up when done:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kind delete cluster --name learning
```

</div>


## Real-world Motivation

Two classic failure modes in software delivery directly motivated containers:

**1. The "It Works on My Machine" problem.** A developer writes code on a laptop and it runs perfectly. They ship the same code to a production server and it crashes. Why? The production server has a different Java version, a missing system library, an older glibc, or a different operating system configuration. The application worked on the laptop not because it was correct everywhere but because it only worked with *that laptop's* exact environment.

**2. The resource starvation (noisy neighbor) problem.** Multiple applications share one server. One application develops a memory leak and gradually consumes all of the server's RAM. The kernel's Out-Of-Memory killer starts terminating processes until the leak is gone. Because nothing isolated one app from another, unrelated healthy applications are killed too. A single bad application takes down the whole machine.

Containers solve both problems:

- They package the application **code plus all of its dependencies** (libraries, runtimes, config) into a single image that runs identically anywhere.
- They restrict how much **CPU, memory, and I/O** an application may use, so one faulty app can no longer starve or crash its neighbors.

Understanding these fundamentals is not academic. When you see a Pod stuck in `CrashLoopBackOff` with exit code 137, or a node mysteriously under memory pressure, the answer lives in the mechanisms covered in this lesson.

### Real Company Examples

**Google:** At Google, everything runs in containers. They invented the concept of Borg, which directly inspired Kubernetes. When you run a search on Google, a container processes it. They use strict cgroup limits to ensure a query from one user does not starve resources from another user's query.

**Netflix:** Netflix uses containers to run its streaming algorithms. By using cgroups, they ensure that the recommendation engine never consumes so much CPU that the actual video streaming service crashes.

## Core Concepts

A container is a **standard Linux process** whose visibility and resource usage are constrained by two kernel features. Nothing more, nothing less.

> Container = Linux process + Namespaces (isolation) + cgroups (limitation)

**Namespaces (isolation): the blindfold.** Namespaces hide parts of the system from a process. Each container gets its own view of the process tree, network interfaces, and filesystem. A process inside a container believes it is alone on the machine. This is achieved by giving each container its own set of kernel data structures for things like PIDs, mounts, and network stacks.

**cgroups (limitation): the leash.** Control Groups limit, account for, and isolate how much CPU, memory, and I/O a collection of processes may use. If a container tries to exceed its memory cgroup limit, the Linux kernel's Out-Of-Memory Killer terminates the offending process.

### Explain Like I'm 12

Imagine you live in a big house with your family. Normally everyone shares the kitchen, the living room, and the electricity. Now imagine we build a soundproof wall inside your room. You cannot hear anyone else and they cannot hear you. From your perspective you are the only person in the house. That is a **namespace**.

Now we put a lock on your electrical panel so you can only use 10% of the house's electricity. If you try to use more, the lights in your room go out. That is a **cgroup**.

A container is simply a room with a soundproof wall (namespace) and an electricity limit (cgroup).

### Explain Like I'm a Junior Engineer

A container is **not** a virtual machine.

- A VM has its own complete guest operating system kernel.
- A container **shares** the host's Linux kernel.

To keep containers isolated, Linux provides two features:

- **Namespaces** give isolation. Key types include PID (processes), NET (network), MNT (mount points), UTS (hostname), IPC (inter-process communication), and USER (user ID mapping).
- **cgroups** give resource accounting and limitation. The kernel's CPU scheduler and memory manager enforce these limits.

### Explain Technically

Containers are simply Linux processes constrained by kernel features:

- **Namespaces** hide shared kernel resources so each container sees a private copy of them.
- **cgroups** bound how many resources (CPU time, memory pages, block and network I/O) those processes can consume.

The container runtime marshals the underlying kernel calls, but it does not add any magic of its own.

### How Kubernetes Implements It Internally

Kubernetes itself does not create containers. The **kubelet**, an agent running on every worker node, communicates with a **Container Runtime Interface (CRI)** implementation such as `containerd` or `CRI-O`. The runtime in turn invokes Linux system calls such as `clone()` and `unshare()` to create the namespaces and cgroups for the container process. The kubelet simply says "run this image".

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl apply --> kubelet --> containerd (CRI) --> Linux kernel
 --> clone()/unshare()
 --> create namespaces and cgroups --> container process
```

</div>


### Why Kubernetes Was Designed That Way

Kubernetes is deliberately decoupled from the underlying hardware and operating system. By relying on standard Linux primitives through the CRI abstraction, Kubernetes can run on any Linux machine. This lets many containers run securely on a single node without interfering with one another, and lets you swap runtimes (containerd, CRI-O) without changing how you write manifests.

## Architecture

To understand containers you must look at the Linux kernel. A container is not a virtual machine. A VM has its own entire operating system kernel. A container shares the host's Linux kernel.

The two mechanisms live inside the shared kernel:

- **Namespaces** isolate what each container can see (its own ID, mount, network space).
- **cgroups** bound what each container can use (CPU, memory, I/O).

Different containers on the same host therefore appear as separate, private machines even though they run on one shared kernel.

### Terminology

| Term | Definition |
|------|------------|
| Namespace | A Linux kernel feature that partitions kernel resources so that one set of processes sees one set of resources while another set sees a different set. |
| cgroup | Control Group. A Linux kernel feature that limits, accounts for, and isolates the resource usage (CPU, memory, disk I/O, network) of a collection of processes. |
| Container Runtime | The software responsible for running containers, for example containerd, CRI-O, or Docker. |
| Image | A read-only template containing instructions and content for creating a container. |
| Volume | A mechanism to persist data outside the container's ephemeral filesystem. |
| OOM Killer | The Linux Out-Of-Memory killer, which terminates processes that exceed their memory cgroup limit. |
| CFS | The Completely Fair Scheduler, the part of the Linux kernel that enforces CPU limits. |

### Namespace Types

| Namespace | Isolates | What the container no longer sees |
|-----------|----------|-----------------------------------|
| PID | Process IDs | The host's other processes; container-only process tree. |
| NET | Network stack | The host's interfaces and routing tables; its own IP address. |
| MNT | Mount points | The host's full filesystem layout; its own mount view. |
| UTS | Hostname and domain | The host hostname; it can set its own. |
| IPC | Inter-process communication | Host POSIX message queues and shared memory. |
| USER | User and group IDs | Host user account mapping; it can map its own UIDs. |

### How It Works Internally

When the kubelet starts a Pod (which contains containers), it reads the Pod spec and configures the two mechanisms:

- For **requests and limits**, it configures cgroups such as `cpu.shares` and `memory.limit_in_bytes`.
- For **isolation**, it configures namespaces such as PID, NET, and MNT.
- If a process exceeds `memory.limit_in_bytes`, the Linux kernel invokes the OOM Killer and terminates the process.

### Step-by-Step Workflow

When you run a container, whether through Docker or Kubernetes, the following steps happen under the hood:

1. The user runs `docker run` or `kubectl apply`.
2. The container runtime receives the instruction.
3. The runtime downloads the image (if not already present locally).
4. The runtime extracts the image filesystem.
5. The runtime calls the Linux kernel to create a new process.
6. The kernel creates new namespaces for the process (PID, NET, MNT, etc.).
7. The kernel applies cgroup limits to the process (CPU, memory).
8. The process starts inside its isolated bubble.

From the container's perspective, it is the only thing running on the machine. From the host's perspective, it is just another process with restricted visibility and resource usage.

### Container Lifecycle

A container is not always running. It passes through a defined set of states:

| State | Description |
|-------|-------------|
| Created | The runtime has registered the container with the OS, but the application process has not started yet. |
| Running | The application process is executing inside the container. |
| Paused | (Optional) The process is frozen by the runtime. All threads are suspended. |
| Stopped | The process has exited or been killed (either intentionally or by the OOM killer). |
| Deleted | The container filesystem and metadata are removed. All traces are gone. |

Understanding the lifecycle matters for debugging. A container stuck in `Created` means the runtime could not start the process. A container that keeps transitioning between `Running` and `Stopped` with high exit codes usually indicates a bug or a missing dependency.

### Containers vs Virtual Machines

| Feature | Virtual Machine (VM) | Container |
|---------|---------------------|-----------|
| OS Kernel | Has its own full guest kernel | Shares the host kernel |
| Isolation | Hardware-level (Hypervisor) | OS-level (Namespaces) |
| Size | Gigabytes (GB) | Megabytes (MB) |
| Boot Time | Minutes | Seconds |
| Resource Overhead | High (runs full OS) | Low (shares kernel) |
| Security Boundary | Stronger (hardware isolation) | Weaker (kernel is shared) |

The shared-kernel model is why containers are fast and lightweight. It is also why you must be careful: if the host kernel panics, all containers on that host die. VMs do not have this problem because each has its own isolated kernel.

### Real Company Examples

**Google:** At Google, everything runs in containers. They invented the concept of Borg, which directly inspired Kubernetes. When you run a search on Google, a container processes it. They use strict cgroup limits to ensure a query from one user does not starve resources from another user's query.

**Netflix:** Netflix uses containers to run its streaming algorithms. By using cgroups, they ensure that the recommendation engine never consumes so much CPU that the actual video streaming service crashes.

### Common Myths

| Myth | Fact |
|------|------|
| "Containers are just lightweight VMs." | This is dangerously wrong. VMs virtualize hardware. Containers virtualize the OS. They do not have their own kernel. If the host kernel panics, all containers on that host die. |
| "Containers are a strong security boundary by default." | Containers provide OS-level isolation, not a hardened boundary. A namespace breakout can grant access to the host. Defense in depth is required. |
| "Docker is the only way to run containers." | Docker is one container runtime. Kubernetes can use containerd, CRI-O, or any CRI-compliant runtime. Docker is not required. |

The result is that the container's resource usage is both accounted for and bounded by the kernel itself, independent of what any user-space component decides to do.

## ASCII Diagrams

Think of a container as a regular Linux process wearing a blindfold (namespaces) and tied to a leash (cgroups).

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
[ Linux Kernel ]
  |
   +----------+        <- Isolation (Blindfold = Namespaces)
   | Process  |        <- It only sees its own PID (e.g. PID 1)
   | (Container) |      <- It only sees its own IP address
   +----------+
  |
   [ cgroups ]         <- Limitation (Leash)
  |
   Max 512MB RAM
   Max 0.5 CPU
```

</div>


### Host View

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
 Host Machine
+--------------------------------------------------------------+
|                      Linux Kernel (Shared)                     |
|                                                                |
|   +-----------------------------+   +-----------------------+   |
|   |  Namespace Container 1 (PID/NET/MNT) |   |  cgroup Container 1 |   |
|   |    - App code              |   |  Max 512MB RAM      |   |
|   |    - Libraries             |   |  Max 0.5 CPU        |   |
|   +-----------------------------+   +-----------------------+   |
|                                                                |
|   +-----------------------------+   +-----------------------+   |
|   |  Namespace Container 2 (PID/NET/MNT) |   |  cgroup Container 2 |   |
|   |    - App code              |   |  Max 1GB RAM        |   |
|   |    - Libraries             |   |  Max 1.0 CPU        |   |
|   +-----------------------------+   +-----------------------+   |
+----------------------------------------------------------------+
```

</div>


Each container believes it owns the machine, while the kernel silently hides the rest (namespace) and caps its appetite (cgroup).

## Hands-on

Objective: **Prove that two containers can run the same process (for example `sh`) and each believes it is Process ID 1, without conflicting.**

This mirrors the `isolation` half of the container story. A matching lab lives at [labs/lab-01-anatomy-of-a-container.md](../../labs/lab-01-anatomy-of-a-container.md).

Step 1 - Check the host's processes:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
ps aux | head -n 10
```

</div>


You will see the host's normal processes, with `systemd` or `init` as PID 1.

Step 2 - Start an isolated container:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
docker run -it --memory="512m" --cpus="1" ubuntu:22.04 /bin/bash
```

</div>


- `-it`: interactive terminal.
- `--memory="512m"`: creates a cgroup limiting RAM to 512MB.
- `--cpus="1"`: creates a cgroup limiting CPU to one core.

Step 3 - Look around inside the container:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
ps aux
```

</div>


The output shows `/bin/bash` as PID 1. The host's `systemd` and other processes are invisible. This is the PID namespace working.

Step 4 - Optional: confirm the cgroup limit is real by running a memory-heavy command and watching the container get killed (see the Mini Project in [Scenario Questions](#scenario-questions) and the Troubleshooting section for the `OOMKilled` result).

Step 5 - Cleanup:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
exit
```

</div>


Verification: You created a Linux namespace in which a process believes it is the only thing running, and a cgroup that restricts its resources.

## Commands

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
# Inspect the host's process tree
ps aux | head -n 10

# Run an isolated container with a memory and CPU cgroup
docker run -it --memory="512m" --cpus="1" ubuntu:22.04 /bin/bash

# See only the container's processes (PID namespace)
ps aux

# Inspect cgroups directly on a Linux host (namespaces/cgroups for this shell)
cat /proc/self/cgroup

# Inspect the memory cgroup limit for the current process
cat /sys/fs/cgroup/memory/memory.limit_in_bytes 2>/dev/null

# Inspect the network namespace
ip link

# Leave the container
exit

# See containers that were killed for exceeding memory limits
docker ps -a

# Inspect exit metadata of a previously run container
docker inspect <container-id> | grep -i oom
```

</div>


## YAML Explanation

Containers do not have to be authored in YAML, but in Kubernetes a Pod manifest's `resources` field is translated by the kubelet into the exact cgroup settings we discussed. This is where namespaces and cgroups meet Kubernetes declarations.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```yaml
apiVersion: v1
kind: Pod
metadata:
  name: resource-demo
spec:
  containers:
 - name: app
   image: nginx:1.25.2-alpine
   resources:
  requests:
 cpu: "0.5"
 memory: "256Mi"
  limits:
 cpu: "1"
 memory: "512Mi"
```

</div>


Field-by-field explanation:

- `requests.cpu` and `requests.memory`: a *guarantee*. These map to cgroup shares (`cpu.shares` and cgroup memory) and reserve capacity so the scheduler places the Pod safely. The kernel guarantees this much.
- `limits.cpu`: a hard ceiling enforced by the Completely Fair Scheduler (CFS). The process may be throttled to stay under it.
- `limits.memory`: a hard ceiling enforced by the memory cgroup. Exceeding it triggers the OOM Killer and the container exits with code 137 (`OOMKilled`).

The rule of thumb: requests protect you from noisy neighbors, limits protect your neighbors from you. In Kubernetes you should usually set requests and limits together.

## Production Notes

From Listing in an image, to operating at scale, some things change:

- **Always set memory limits.** If a container leaks, it would otherwise consume the whole node and crash critical system processes. Setting the memory limit gives the kernel a boundary it can enforce before damage spreads.
- **Run as non-root.** Even though containers are isolated, if an attacker escapes the namespace they are root on the host node. Use a dedicated non-root user in the image and a read-only root filesystem.
- **Pin image tags.** Never use `latest`. If you use `nginx:latest`, a new version might be pulled tomorrow that breaks your app. Use `nginx:1.25.2-alpine` and promote images by immutable digest in serious environments.
- **Set CPU limits carefully.** Aggressive CPU limits can cause CFS throttling and latency spikes. Measure before capping.
- **Do not store state inside the container.** A container is ephemeral by design. Use volumes for anything that must survive a restart.
- **Distinguish requests from limits.** In production, requests protect you and limits protect neighbors. Match them to expected capacity and headroom.

### When to Use / When NOT to Use

Use containers when you need:

- Microservices architecture.
- Identical behavior across dev, staging, and prod.
- To pack many applications onto a single server efficiently.

Do NOT use containers when:

- The workload needs strict hardware-level isolation or custom kernel modules. Use a VM.
- The application needs a specific kernel version to run, for example a specialized network appliance. Containers share the host kernel.

### Performance and Security Considerations

**Performance:** Containers have near-zero performance overhead compared to bare metal because they use the host kernel directly. However, with strict CPU limits the Linux CFS may throttle the CPU, which can cause latency spikes. Tune limits to your real workload.

**Security:** Containers are not a security boundary by default. If an attacker escapes the namespace (a container breakout), they gain access to the host. Mitigate by running with a read-only filesystem, dropping all Linux capabilities where possible, using rootless builds, and applying namespace-isolation plus resource limits at the cluster level (covered in Module 07).

## Best Practices

- Set memory and CPU limits on every container.
- Run application processes as a non-root user with minimal capabilities.
- Pin images to immutable tags or digests, never `latest`.
- Use volumes for any persistent state.
- Keep images small: use a minimal base, multi-stage builds, and remove unnecessary packages.
- Place requests (guarantee) and limits (ceiling) deliberately and review them under load.
- Prefer read-only root filesystems and drop the `ALL` capabilities, then re-add only what is needed.
- Never store credentials or secrets in the image; inject them via Secrets (Module 06).

## Common Mistakes

| Mistake | Why It Happens | How to Avoid It |
|---------|----------------|-----------------|
| Running containers as root | Convenience; base images default to root | Add a non-root user, run with `USER` in the Dockerfile, drop capabilities. |
| Not setting resource limits | Oversight, or fear of throttling | Always set `resources.limits`; start from observed baselines. |
| Storing data inside the container | Not understanding containers are ephemeral | Use volumes or Persistent Volumes for state. |
| Using `latest` tags | Speed of iteration | Use pinned tags, then promote by digest. |
| Treating containers as VMs | Confusing isolation models | Remember the shared kernel; security and kernel assumptions differ. |
| Blindly setting huge CPU limits | Trying to avoid throttling | Measure real usage and set matching requests and limits. |

## Troubleshooting

**Symptom: container dies immediately with exit code 137 and is reported `OOMKilled`.**
Cause: the Linux kernel terminated the process because it exceeded the memory limit set by the memory cgroup.
Fix: increase the memory limit in the container or Pod configuration, or fix the memory leak in the application code.

Diagnosis steps:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
# List all containers, including stopped ones
docker ps -a

# Inspect the OOM/state of a specific container
docker inspect <container-id> | grep -i -E "state|oom"

# On Kubernetes
kubectl describe pod <pod-name>
kubectl get pod <pod-name> -o jsonpath='{.status.containerStatuses[0].state}'
```

</div>


Other frequent issues:

- **`CrashLoopBackOff`**: the process exits immediately, often due to missing config or a failed start. Check logs.
- **High latency under CPU limit**: CFS throttling. Relax the CPU limit or request more CPU.
- **Cannot see host processes**: expected inside a PID namespace. Use the host PID namespace if you intentionally want to see them.
- **`Permission denied` on startup**: often the container runs as root or lacks a device/capability.

## Interview Questions

If asked about this topic, be precise and concrete.

**Q: What is the difference between a container and a virtual machine?**
A: A VM virtualizes the hardware and runs a full guest operating system kernel. A container shares the host's kernel and uses Linux features, namespaces for isolation and cgroups for resource limits.
*Common wrong answer:* "Containers are just smaller VMs." This fails to mention the shared kernel, which is the defining difference.

**Q: How do containers isolate processes if they share the same kernel?**
A: Through Linux namespaces. Namespace types such as PID, NET, and MNT restrict what a process can see, making it believe it is the only process on the system.

**Q: What is an `OOMKilled` container and which kernel feature is responsible?**
A: An `OOMKilled` container tried to consume more memory than allowed. The Linux kernel's cgroup feature enforces the limit, and when it is breached the OOM Killer terminates the process.

**Q: Does Kubernetes run containers directly?**
A: No. The kubelet talks to a Container Runtime Interface (CRI) implementation, for example containerd or CRI-O, which makes the kernel calls that create the namespaces and cgroups.

**Q: What namespace types do you know and what do they isolate?**
A: PID (processes), NET (network stack), MNT (mount points), UTS (hostname), IPC (inter-process communication), and USER (user and group IDs).

**Q: Are containers a strong security boundary by default?**
A: No. They provide OS-level isolation, not a hardened boundary. A namespace breakout can grant access to the host. Defense in depth is required.

## Scenario Questions

**Scenario 1:** You have two containers on the same node. Container A starts consuming 100% of the CPU and container B becomes unresponsive. Why did this happen, and how do you fix it?
A: Container A most likely has no CPU cgroup limit, so it starves the node of CPU resources. Apply CPU requests and limits so the kernel scheduler throttles container A, leaving CPU for container B.

**Scenario 2 (Mini Project - The Resource Hog):** Prove the OOM behavior yourself.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
# Run a container with NO memory limit and observe how it affects the host
docker run -it ubuntu:22.04 /bin/bash
# inside: run yes > /dev/null and observe CPU saturation

# Stop it, then run again with a hard memory limit
docker run -it --memory="100m" ubuntu:22.04 /bin/bash
# inside: run a command that allocates a lot of RAM
```

</div>


Observe that the unlimited container can destabilize the CPU, while the limited container is killed as soon as it exceeds 100MB.

## Quiz

1. What do cgroups provide?
   - A. Networking isolation
   - B. Resource accounting and limits for CPU, memory, and I/O
   - C. The container image format
   - D. A separate operating system kernel

2. Which statement about containers is correct?
   - A. Containers have their own full kernel
   - B. Containers share the host's Linux kernel
   - C. Containers require a hypervisor
   - D. Containers cannot run on Linux

3. Which kernel feature enforces a memory limit and triggers the OOM killer?
   - A. Namespaces
   - B. cgroups
   - C. iptables
   - D. SELinux

4. The PID namespace lets a container process believe it is which PID?
   - A. 0
   - B. 1
   - C. 42
   - D. 65535

5. What does the kubelet actually instruct the runtime to do?
   - A. Compile the application
   - B. Run a container image via the CRI
   - C. Install a hypervisor
   - D. Create a virtual machine

Answers: 1-B, 2-B, 3-B, 4-B, 5-B.

## Revision

One-minute revision:

- A container is a standard Linux process.
- Namespaces isolate what the process sees.
- cgroups limit what the process can use.
- Kubernetes does not run containers itself; it tells a container runtime, which tells the Linux kernel to create namespaces and cgroups.
- Not a VM: containers share the host kernel; VMs have their own kernel.

Memory trick:

- Namespace = the blindfold (isolation).
- cgroup = the leash (limitation).

Key facts:

- Container = Process + Namespace + cgroup.
- Exceeding a memory cgroup limit triggers the OOM Killer (exit code 137).
- CPU limits are enforced by the Completely Fair Scheduler (CFS).

## Cheat Sheet

| Command / Concept | What it does |
|-------------------|--------------|
| `docker run -it --memory="512m" ubuntu` | Runs a container with a 512MB RAM cgroup limit. |
| `docker run -it --cpus="1" ubuntu` | Runs a container with a one-CPU cgroup limit. |
| `ps aux` | Lists running processes; inside a container it shows only that container's PIDs. |
| `OOMKilled` (exit 137) | Kernel killed the process for exceeding its cgroup memory limit. |
| `/proc/self/cgroup` | Shows the cgroups the current process belongs to. |
| `kubectl run` / Pod `resources` | The Kubernetes way to express requests and limits, mapped to cgroups by the kubelet. |

## References

- [Kubernetes Documentation: Containers](https://kubernetes.io/docs/concepts/containers/)
- [Kubernetes Documentation: Resource Management for Pods and Containers](https://kubernetes.io/docs/concepts/configuration/manage-resources-containers/)
- [Linux man page: unshare(2)](https://man7.org/linux/man-pages/man2/unshare.2.html)
- [Linux man page: namespaces(7)](https://man7.org/linux/man-pages/man7/namespaces.7.html)
- [Linux man page: cgroups(7)](https://man7.org/linux/man-pages/man7/cgroups.7.html)
- [Docker Documentation](https://docs.docker.com/)
- [containerd](https://containerd.io/)
- [CRI-O](https://cri-o.io/)

## Standalone Diagrams

For a larger, reusable view of the concepts above, see these ASCII diagrams:

- [`01-fundamentals-container-anatomy.txt`](../../diagrams/01-fundamentals-container-anatomy.txt)  — 01 Fundamentals Container Anatomy

## Related Lessons

- [Module 03: Workloads - Pods](../03-workloads/README.md) - why Pods, not containers, are the smallest unit in Kubernetes.
- [Module 06: Configuration - resource requests and limits](../06-configuration/README.md) - how namespaces and cgroups map to Kubernetes `resources`.
- [Module 07: Security - image security](../07-security/README.md) - running containers safely as non-root.
- [Module 13: Troubleshooting - workload diagnosis](../13-troubleshooting/README.md) - diagnosing `OOMKilled` and resource issues.

## Coming Next

Now that you understand the low-level building blocks, the next lesson moves up one level: what container orchestration is, why manually managing dozens of containers breaks down, and the problems Kubernetes was built to solve. The thinking "container = process + isolation + limits" will motivate everything that follows.


<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">



# **درس اول: کالبدشناسی یک کانتینر (Namespaces و cgroups)**

این درس درباره ساختار داخلی کانتینرها در سطح کرنل لینوکس است. هدف این است که بفهمیم کانتینر واقعاً چیست، چطور فرآیندها را از یکدیگر جدا می‌کند و چطور مصرف منابعی مانند CPU و RAM را محدود می‌کند.

## **فهرست مطالب**

1. اهداف یادگیری
2. پیش‌نیازها
3. انگیزه‌های دنیای واقعی
4. مفاهیم اصلی
5. معماری کانتینر
6. نمودارهای معماری
7. تمرین عملی (Hands-on)
8. دستورات
9. توضیح YAML
10. نکات محیط Production
11. بهترین روش‌ها
12. اشتباهات رایج
13. عیب‌یابی
14. سؤالات مصاحبه
15. سؤالات سناریومحور
16. آزمون
17. مرور درس
18. برگه تقلب (Cheat Sheet)
19. منابع
20. درس‌های مرتبط
21. موضوع درس بعدی

## **۱. اهداف یادگیری (Learning Objectives)**

در پایان این درس باید بتوانید:

- توضیح دهید کانتینر در سطح کرنل لینوکس واقعاً چیست، نه صرفاً یک جعبه برای اجرای برنامه‌ها.
- تفاوت Linux Namespaces و cgroups را توضیح دهید:
   - Namespaces مشخص می‌کنند یک فرآیند چه چیزهایی را می‌تواند ببیند.
   - cgroups مشخص می‌کنند یک فرآیند چه مقدار منابع می‌تواند مصرف کند.
- کانتینرها را با ماشین‌های مجازی (VM) مقایسه کنید و مدل استفاده از کرنل مشترک را توضیح دهید.
- توضیح دهید Kubernetes، رابط CRI و کرنل لینوکس چگونه با یکدیگر برای اجرای کانتینر همکاری می‌کنند.
- با Docker یک کانتینر ایجاد کنید، آن را بررسی کنید و در پایان حذف کنید تا واقعی بودن Namespaces و cgroups را عملاً مشاهده کنید.
- سیگنال‌های رایج محیط Production مانند `OOMKilled` و کد خروج `137` را توضیح دهید.

این درس پایه مفهومی تمام درس‌های بعدی است. اگر این مفاهیم را به‌خوبی یاد بگیرید، عیب‌یابی مشکلات محیط Production در آینده بسیار ساده‌تر خواهد شد.

## **۲. پیش‌نیازها (Prerequisites)**

- یک سیستم لینوکس (ترجیحاً Ubuntu) یا دسترسی به ترمینال.
- آشنایی مقدماتی با ترمینال و اجرای دستورات.
- نصب بودن Docker برای انجام تمرین‌های عملی.

اگر Docker در دسترس نباشد، مفاهیم همچنان قابل یادگیری هستند و می‌توان دستورات را مستقیماً روی سیستم لینوکس اجرا کرد؛ البته ممکن است خروجی کمی متفاوت باشد.

برای این درس نیازی به دانش قبلی Kubernetes ندارید. آموزش از مفاهیم پایه شروع می‌شود.

### **نصب Docker**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
# Ubuntu / Debian
sudo apt-get update
sudo apt-get install -y docker.io
sudo usermod -aG docker $USER

# برای اعمال تغییرات گروه، از سیستم خارج شوید
# و دوباره وارد شوید.

# بررسی نصب
docker --version
```

</div>


### **نصب اختیاری kind برای درس‌های بعدی**

در ادامه این دوره به یک کلاستر Kubernetes نیاز خواهیم داشت. بنابراین می‌توانید از همین حالا ابزار kind را نصب کنید.

`kind` ابزاری برای اجرای کلاستر Kubernetes با استفاده از کانتینرهاست.

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
# Linux (amd64)
curl -Lo ./kind https://kind.sigs.k8s.io/dl/v0.23.0/kind-linux-amd64

chmod +x ./kind
sudo mv ./kind /usr/local/bin/kind

# ایجاد کلاستر
kind create cluster --name learning

# بررسی وضعیت
kubectl cluster-info --context kind-learning
kubectl get nodes
```

</div>


برای حذف کلاستر پس از پایان کار:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kind delete cluster --name learning
```

</div>


## **۳. انگیزه‌های دنیای واقعی (Real-world Motivation)**

دو مشکل اساسی در تحویل و اجرای نرم‌افزار باعث شکل‌گیری ایده کانتینرها شدند.

### **مشکل اول: روی سیستم من کار می‌کند!**

فرض کنید یک برنامه‌نویس کدی را روی لپ‌تاپ خود می‌نویسد و برنامه بدون مشکل اجرا می‌شود.

اما وقتی همان کد را به سرور Production منتقل می‌کند، برنامه از کار می‌افتد.

چرا؟

چون ممکن است سرور Production شرایط متفاوتی داشته باشد:

- نسخه متفاوتی از Java نصب شده باشد.
- یک کتابخانه سیستمی موردنیاز وجود نداشته باشد.
- نسخه قدیمی‌تری از glibc نصب شده باشد.
- تنظیمات سیستم‌عامل متفاوت باشد.

در واقع برنامه روی لپ‌تاپ اجرا می‌شد، نه به این دلیل که در همه محیط‌ها درست کار می‌کرد، بلکه چون با شرایط دقیق همان لپ‌تاپ سازگار بود.

### **مشکل دوم: کمبود منابع و مشکل همسایه پرمصرف (Noisy Neighbor)**

فرض کنید چندین برنامه روی یک سرور مشترک اجرا می‌شوند.

یکی از برنامه‌ها دچار Memory Leak می‌شود و به‌تدریج تمام RAM سرور را مصرف می‌کند.

در این شرایط، مکانیزم Out-Of-Memory Killer در کرنل لینوکس شروع به متوقف کردن فرآیندها می‌کند تا مشکل کمبود حافظه برطرف شود.

اما چون هیچ مکانیزمی برنامه‌ها را از نظر مصرف منابع از یکدیگر جدا نکرده است، ممکن است برنامه‌های سالم و نامرتبط نیز متوقف شوند.

در نتیجه یک برنامه معیوب می‌تواند کل سرور را از کار بیندازد.

### **کانتینرها چگونه این مشکلات را حل می‌کنند؟**

کانتینرها دو راهکار اصلی ارائه می‌دهند:

1. کد برنامه به همراه تمام وابستگی‌های آن، شامل کتابخانه‌ها، Runtimeها و تنظیمات، در قالب یک Image بسته‌بندی می‌شود. این Image در محیط‌های مختلف رفتار یکسانی خواهد داشت.
2. میزان مصرف CPU، حافظه و ورودی/خروجی هر برنامه محدود می‌شود تا یک برنامه معیوب نتواند منابع برنامه‌های دیگر را تمام کند.

درک این مفاهیم صرفاً یک موضوع تئوری نیست.

برای مثال، وقتی در محیط Kubernetes با یک Pod مواجه می‌شوید که در وضعیت `CrashLoopBackOff` قرار دارد و کد خروج آن `137` است، یا وقتی یک Node بدون دلیل مشخص با کمبود حافظه مواجه می‌شود، پاسخ بسیاری از این مشکلات در همین مفاهیم قرار دارد.

### **نمونه شرکت‌های واقعی**

**Google:**

در گوگل استفاده از کانتینرها بسیار گسترده است. این شرکت سیستم Borg را توسعه داد که مستقیماً الهام‌بخش Kubernetes شد.

گوگل از محدودیت‌های سخت‌گیرانه cgroups استفاده می‌کند تا درخواست یک کاربر نتواند منابع موردنیاز درخواست‌های دیگر را مصرف کند.

**Netflix:**

نتفلیکس از کانتینرها برای اجرای الگوریتم‌های مربوط به سرویس Streaming استفاده می‌کند.

با کمک cgroups، مصرف CPU موتور پیشنهاد فیلم کنترل می‌شود تا این بخش نتواند منابع موردنیاز سرویس اصلی پخش ویدئو را از بین ببرد.

## **۴. مفاهیم اصلی (Core Concepts)**

یک کانتینر در واقع یک فرآیند استاندارد لینوکس است که میزان دسترسی آن به منابع سیستم و میزان مصرف منابعش توسط دو قابلیت کرنل محدود شده است.

فرمول اصلی:

# **Container**

## **Linux Process + Namespaces + cgroups**

Namespaces

**جداسازی (Isolation)**

مشخص می‌کند فرآیند چه چیزهایی را می‌تواند ببیند.

cgroups

**محدودیت منابع (Limitation)**

مشخص می‌کند فرآیند چه مقدار منابع می‌تواند مصرف کند.

### **۴.۱. Namespaces (جداسازی)**

Namespaces را مانند یک چشم‌بند در نظر بگیرید.

این قابلیت بخش‌هایی از سیستم را از دید یک فرآیند مخفی می‌کند.

هر کانتینر نمای مخصوص خود را از موارد زیر دارد:

- درخت فرآیندها (Process Tree)
- رابط‌های شبکه (Network Interfaces)
- سیستم فایل (Filesystem)

بنابراین فرآیندی که داخل کانتینر اجرا می‌شود، تصور می‌کند به‌تنهایی روی سیستم قرار دارد.

این کار با اختصاص ساختارهای داده جداگانه کرنل برای مواردی مانند PID، Mount و Network Stack انجام می‌شود.

### **۴.۲. cgroups (محدودیت منابع)**

cgroups مخفف Control Groups است.

این قابلیت برای کنترل، محاسبه و محدود کردن میزان مصرف منابع توسط مجموعه‌ای از فرآیندها استفاده می‌شود.

از جمله:

- CPU
- حافظه RAM
- ورودی و خروجی دیسک
- ورودی و خروجی شبکه

اگر یک کانتینر بخواهد از محدودیت حافظه تعیین‌شده در Memory cgroup عبور کند، مکانیزم OOM Killer در کرنل لینوکس فرآیند متخلف را متوقف می‌کند.

### **توضیح ساده برای درک بهتر (Explain Like I'm 12)**

فرض کنید با خانواده خود در یک خانه بزرگ زندگی می‌کنید.

همه به‌صورت مشترک از آشپزخانه، اتاق نشیمن و برق استفاده می‌کنند.

حالا تصور کنید داخل اتاق شما یک دیوار عایق صدا بسازیم.

شما صدای دیگران را نمی‌شنوید و آن‌ها هم صدای شما را نمی‌شنوند.

از دید شما انگار تنها فرد خانه هستید.

این همان Namespace است.

حالا فرض کنید روی کنتور برق اتاق شما محدودیتی قرار دهیم تا فقط بتوانید از ۱۰ درصد برق کل خانه استفاده کنید.

اگر بیشتر از این مقدار مصرف کنید، برق اتاق شما قطع می‌شود.

این همان cgroup است.

پس:

**کانتینر = یک اتاق با دیوار عایق صدا (Namespace) و محدودیت مصرف برق (cgroup).**

### **توضیح برای یک مهندس تازه‌کار (Junior Engineer)**

کانتینر ماشین مجازی نیست.

- ماشین مجازی (VM) سیستم‌عامل و کرنل مستقل خودش را دارد.
- کانتینر از کرنل لینوکس میزبان استفاده می‌کند.

برای جداسازی کانتینرها، لینوکس دو قابلیت ارائه می‌دهد:

**Namespaces:** مسئول جداسازی هستند. انواع مهم آن‌ها:

- PID: جداسازی فرآیندها
- NET: جداسازی شبکه
- MNT: جداسازی نقاط Mount
- UTS: جداسازی نام میزبان
- IPC: جداسازی ارتباط بین فرآیندها
- USER: جداسازی شناسه کاربران و گروه‌ها

**cgroups:** مسئول محاسبه و محدود کردن مصرف منابع هستند.

زمان‌بند CPU و مدیر حافظه کرنل، این محدودیت‌ها را اعمال می‌کنند.

### **توضیح فنی (Explain Technically)**

کانتینرها در اصل فرآیندهای لینوکس هستند که با قابلیت‌های کرنل محدود شده‌اند:

- Namespaces منابع مشترک کرنل را از دید فرآیند مخفی می‌کنند تا هر فرآیند نمای خصوصی خودش را داشته باشد.
- cgroups مشخص می‌کنند فرآیندها چه مقدار از منابعی مانند زمان CPU، صفحات حافظه و ورودی/خروجی را می‌توانند مصرف کنند.
- Container Runtime فراخوانی‌های لازم به کرنل را مدیریت می‌کند؛ اما خودش قابلیت جادویی جدیدی به کرنل اضافه نمی‌کند.

## **۵. Kubernetes در پشت صحنه چگونه این کار را انجام می‌دهد؟**

Kubernetes خودش مستقیماً کانتینر ایجاد نمی‌کند.

در هر Worker Node، یک Agent به نام `kubelet` اجرا می‌شود.

kubelet با پیاده‌سازی رابط Container Runtime Interface یا همان CRI ارتباط برقرار می‌کند.

برای مثال:

- containerd
- CRI-O

سپس Runtime با استفاده از System Callهای لینوکس مانند `clone()` و `unshare()`، Namespaceها و cgroupهای مربوط به فرآیند کانتینر را ایجاد می‌کند.

در واقع kubelet فقط دستور اجرای Image را صادر می‌کند.

**kubectl apply**

**kubelet**

**containerd (CRI)**

**Linux Kernel**

clone() / unshare()

**ایجاد Namespaces و cgroups**

Container Process

### **چرا Kubernetes با این معماری طراحی شده است؟**

Kubernetes عمداً از سخت‌افزار و سیستم‌عامل زیرین مستقل طراحی شده است.

با استفاده از قابلیت‌های استاندارد لینوکس از طریق رابط CRI، Kubernetes می‌تواند روی سیستم‌های مختلف لینوکسی اجرا شود.

مزایای این طراحی:

- اجرای امن تعداد زیادی کانتینر روی یک Node
- جلوگیری از تداخل کانتینرها با یکدیگر
- امکان تعویض Runtime مانند containerd و CRI-O بدون نیاز به تغییر نحوه نوشتن Manifestهای Kubernetes

## **۶. معماری کانتینر (Architecture)**

برای درک کانتینر باید به کرنل لینوکس نگاه کنیم.

کانتینر ماشین مجازی نیست.

ماشین مجازی کرنل سیستم‌عامل مستقل دارد، اما کانتینر از کرنل میزبان استفاده می‌کند.

دو مکانیزم اصلی داخل همین کرنل مشترک قرار دارند:

- Namespaces: مشخص می‌کنند هر کانتینر چه چیزهایی را می‌تواند ببیند.
- cgroups: مشخص می‌کنند هر کانتینر چه مقدار منابع می‌تواند مصرف کند.

به همین دلیل چند کانتینر روی یک میزبان، مانند چند ماشین مستقل و خصوصی به نظر می‌رسند؛ در حالی که همگی از یک کرنل مشترک استفاده می‌کنند.

### **اصطلاحات مهم**

| اصطلاح            | تعریف                                                                                |
| ----------------- | ------------------------------------------------------------------------------------ |
| Namespace         | قابلیت کرنل لینوکس برای تقسیم منابع کرنل و ایجاد دیدگاه‌های مجزا برای فرآیندها       |
| cgroup            | قابلیت کرنل برای محدودسازی، محاسبه و جداسازی مصرف منابع                              |
| Container Runtime | نرم‌افزاری برای اجرای کانتینرها، مانند containerd، CRI-O و Docker                    |
| Image             | قالب فقط‌خواندنی که دستورالعمل‌ها و محتوای لازم برای ایجاد کانتینر را در خود دارد    |
| Volume            | مکانیزمی برای نگهداری اطلاعات خارج از سیستم فایل موقت کانتینر                        |
| OOM Killer        | مکانیزم لینوکس برای متوقف کردن فرآیندها در شرایط اتمام حافظه                         |
| CFS               | زمان‌بند Completely Fair Scheduler در کرنل لینوکس که محدودیت‌های CPU را اعمال می‌کند |

### **انواع Namespace**

| نوع  | چه چیزی را جدا می‌کند؟  | نتیجه                             |
| ---- | ----------------------- | --------------------------------- |
| PID  | شناسه فرآیندها          | فرآیندهای میزبان دیده نمی‌شوند    |
| NET  | پشته شبکه               | رابط‌ها و IP مستقل                |
| MNT  | نقاط Mount              | نمای مستقل از سیستم فایل          |
| UTS  | Hostname و Domain       | نام میزبان مستقل                  |
| IPC  | ارتباط بین فرآیندها     | حافظه مشترک و Message Queue مستقل |
| USER | شناسه کاربران و گروه‌ها | نگاشت مستقل UID و GID             |

### **عملکرد داخلی**

وقتی kubelet یک Pod را اجرا می‌کند، مشخصات Pod را می‌خواند و دو مکانیزم اصلی را پیکربندی می‌کند:

1. برای Requestها و Limitها، تنظیمات cgroups مانند `cpu.shares` و `memory.limit_in_bytes` را اعمال می‌کند.
2. برای جداسازی، Namespaceهایی مانند PID، NET و MNT را تنظیم می‌کند.

اگر فرآیندی از محدودیت `memory.limit_in_bytes` عبور کند، کرنل لینوکس OOM Killer را فعال کرده و فرآیند را متوقف می‌کند.

### **مراحل اجرای یک کانتینر**

وقتی از طریق Docker یا Kubernetes یک کانتینر اجرا می‌کنید، مراحل زیر در پشت صحنه اتفاق می‌افتند:

1. کاربر دستور `docker run` یا `kubectl apply` را اجرا می‌کند.
2. دستور به Container Runtime می‌رسد.
3. اگر Image قبلاً دانلود نشده باشد، Runtime آن را دریافت می‌کند.
4. فایل‌های Image استخراج می‌شوند.
5. Runtime از کرنل لینوکس می‌خواهد یک فرآیند جدید ایجاد کند.
6. کرنل Namespaceهای جدیدی مانند PID، NET و MNT ایجاد می‌کند.
7. محدودیت‌های cgroup مانند CPU و حافظه اعمال می‌شوند.
8. فرآیند در محیط ایزوله‌شده خود اجرا می‌شود.

از دید کانتینر، تنها خودش روی سیستم اجرا می‌شود؛ اما از دید میزبان، کانتینر صرفاً یک فرآیند دیگر است که دید و مصرف منابع آن محدود شده است.

## **۷. چرخه عمر کانتینر (Container Lifecycle)**

یک کانتینر همیشه در حال اجرا نیست. در طول عمر خود وضعیت‌های مختلفی را تجربه می‌کند.

| وضعیت   | توضیح                                                                       |
| ------- | --------------------------------------------------------------------------- |
| Created | Runtime کانتینر را در سیستم ثبت کرده، اما فرآیند برنامه هنوز شروع نشده است. |
| Running | فرآیند برنامه داخل کانتینر در حال اجراست.                                   |
| Paused  | (اختیاری) فرآیند توسط Runtime متوقف موقت شده و تمام Threadها معلق هستند.    |
| Stopped | فرآیند خارج شده یا متوقف شده است؛ چه به‌صورت عمدی و چه توسط OOM Killer.     |
| Deleted | فایل‌سیستم و Metadata کانتینر حذف شده‌اند و اثری از آن باقی نمانده است.     |

درک چرخه عمر برای عیب‌یابی اهمیت زیادی دارد.

- اگر کانتینر در وضعیت `Created` گیر کند، احتمالاً Runtime نتوانسته فرآیند را اجرا کند.
- اگر کانتینر مرتباً بین `Running` و `Stopped` جابه‌جا شود و کدهای خروج غیرعادی داشته باشد، معمولاً مشکل از برنامه یا وابستگی‌های ناقص آن است.

## **۸. مقایسه کانتینر و ماشین مجازی (Containers vs Virtual Machines)**

| ویژگی           | ماشین مجازی (VM)                      | کانتینر                        |
| --------------- | ------------------------------------- | ------------------------------ |
| کرنل سیستم‌عامل | کرنل مستقل دارد                       | از کرنل میزبان استفاده می‌کند  |
| جداسازی         | در سطح سخت‌افزار با Hypervisor        | در سطح سیستم‌عامل با Namespace |
| اندازه          | چند گیگابایت                          | چند مگابایت                    |
| زمان راه‌اندازی | چند دقیقه                             | چند ثانیه                      |
| سربار منابع     | زیاد، چون سیستم‌عامل کامل اجرا می‌شود | کم، چون کرنل مشترک است         |
| مرز امنیتی      | قوی‌تر به دلیل جداسازی سخت‌افزاری     | ضعیف‌تر به دلیل کرنل مشترک     |

مدل استفاده از کرنل مشترک دلیل اصلی سرعت و سبک بودن کانتینرهاست.

اما همین موضوع باعث می‌شود احتیاط بیشتری لازم باشد.

اگر کرنل میزبان دچار Kernel Panic شود، تمام کانتینرهای روی آن میزبان از کار می‌افتند.

ماشین‌های مجازی چنین مشکلی را به همین شکل ندارند، زیرا هرکدام کرنل مستقل خودشان را دارند.

### **نمونه‌های واقعی شرکت‌ها**

**Google:** از کانتینرها در مقیاس گسترده استفاده می‌کند. سیستم Borg این شرکت الهام‌بخش مستقیم Kubernetes بوده است. محدودیت‌های cgroup مانع از آن می‌شوند که درخواست یک کاربر منابع درخواست کاربران دیگر را مصرف کند.

**Netflix:** از کانتینرها برای اجرای الگوریتم‌های Streaming استفاده می‌کند. cgroups کمک می‌کنند موتور پیشنهاد فیلم تمام منابع CPU موردنیاز سرویس پخش ویدئو را مصرف نکند.

### **باورهای اشتباه رایج (Common Myths)**

| باور اشتباه                                                | واقعیت                                                                                                                                   |
| ---------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------- |
| کانتینرها فقط VMهای سبک هستند.                             | این تصور اشتباه است. VM سخت‌افزار را مجازی‌سازی می‌کند، اما کانتینر سیستم‌عامل را در سطح کرنل ایزوله می‌کند. کانتینر کرنل مستقل ندارد.   |
| کانتینرها به‌صورت پیش‌فرض مرز امنیتی بسیار قدرتمندی دارند. | کانتینرها جداسازی در سطح سیستم‌عامل ارائه می‌دهند، نه یک مرز امنیتی کاملاً مقاوم. خروج از Namespace می‌تواند دسترسی به میزبان ایجاد کند. |
| تنها راه اجرای کانتینر Docker است.                         | Docker فقط یکی از Runtimeهاست. Kubernetes می‌تواند از containerd، CRI-O یا Runtimeهای سازگار با CRI استفاده کند.                         |

نتیجه این است که مصرف منابع کانتینر مستقیماً توسط کرنل کنترل و محدود می‌شود و این موضوع مستقل از تصمیمات نرم‌افزارهای User Space است.

## **۹. نمودارهای ASCII**

کانتینر را مانند یک فرآیند معمولی لینوکس تصور کنید که:

- یک چشم‌بند دارد (Namespaces).
- با یک قلاده محدود شده است (cgroups).

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
  [ Linux Kernel ]
   |
   |
  +--------------+
  |   Process    |  <-- Namespaces
  |  (Container) |      جداسازی
  +--------------+
   |
   |
  [ cgroups ]  <-- محدودیت منابع
   |
 Max 512MB RAM
 Max 0.5 CPU
```

</div>


در این مثال:

- فرآیند فقط PIDهای مربوط به محیط خودش را می‌بیند؛ مثلاً PID 1.
- فقط IP مربوط به شبکه خودش را می‌بیند.
- حداکثر 512 مگابایت RAM می‌تواند مصرف کند.
- حداکثر 0.5 واحد CPU در اختیار دارد.

### **نمای میزبان (Host View)**

در سیستم میزبان، چند کانتینر از یک کرنل مشترک استفاده می‌کنند:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
+------------------------------------------------------+
|                  Host Machine                        |
|                                                      |
|              Linux Kernel (Shared)                   |
|                                                      |
|  +----------------------+  +----------------------+  |
|  | Namespace Container 1|  | cgroup Container 1   |  |
|  |                      |  |                      |  |
|  | - App code           |  | Max 512MB RAM        |  |
|  | - Libraries          |  | Max 0.5 CPU          |  |
|  +----------------------+  +----------------------+  |
|                                                      |
|  +----------------------+  +----------------------+  |
|  | Namespace Container 2|  | cgroup Container 2   |  |
|  |                      |  |                      |  |
|  | - App code           |  | Max 1GB RAM          |  |
|  | - Libraries          |  | Max 1.0 CPU          |  |
|  +----------------------+  +----------------------+  |
|                                                      |
+------------------------------------------------------+
```

</div>


هر کانتینر تصور می‌کند مالک کل ماشین است، درحالی‌که کرنل به‌صورت نامرئی بقیه منابع را از دید آن مخفی می‌کند (Namespace) و میزان مصرف آن را محدود می‌کند (cgroup).

## **۱۰. تمرین عملی (Hands-on)**

**هدف:** اثبات کنیم دو کانتینر می‌توانند یک فرآیند یکسان (مثلاً `sh`) را اجرا کنند و هرکدام تصور کنند شناسه فرآیندشان PID 1 است، بدون اینکه با یکدیگر تداخل داشته باشند.

این تمرین بخش جداسازی کانتینرها را نشان می‌دهد.

### **مرحله اول: بررسی فرآیندهای میزبان**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
ps aux | head -n 10
```

</div>


فرآیندهای معمول سیستم را مشاهده خواهید کرد.

معمولاً `systemd` یا `init` دارای PID برابر با 1 است.

### **مرحله دوم: اجرای یک کانتینر ایزوله‌شده**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
docker run -it --memory="512m" --cpus="1" ubuntu:22.04 /bin/bash
```

</div>


معنی پارامترها:

- `-it`: اجرای کانتینر با ترمینال تعاملی.
- `--memory="512m"`: ایجاد محدودیت cgroup برای RAM به میزان 512 مگابایت.
- `--cpus="1"`: ایجاد محدودیت cgroup برای استفاده از یک هسته CPU.

### **مرحله سوم: بررسی محیط داخل کانتینر**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
ps aux
```

</div>


خروجی نشان می‌دهد که فرآیند `/bin/bash` دارای PID برابر با 1 است.

فرآیندهای میزبان مانند systemd و سایر برنامه‌ها از دید کانتینر قابل مشاهده نیستند.

این همان عملکرد PID Namespace است.

### **مرحله چهارم: بررسی اختیاری محدودیت حافظه**

می‌توانید یک دستور با مصرف حافظه زیاد اجرا کنید و مشاهده کنید که کانتینر چگونه متوقف می‌شود.

برای این کار به بخش پروژه کوچک در سؤالات سناریومحور و بخش عیب‌یابی مراجعه کنید.

### **مرحله پنجم: خروج و پاک‌سازی**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
exit
```

</div>


**نتیجه تمرین:**

شما یک Linux Namespace ایجاد کردید که در آن فرآیند تصور می‌کند تنها فرآیند در حال اجرای سیستم است.

همچنین یک cgroup ایجاد کردید که مصرف منابع آن را محدود می‌کند.

## **۱۱. دستورات مهم (Commands)**

### **بررسی فرآیندهای میزبان**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
ps aux | head -n 10
```

</div>


### **اجرای کانتینر با محدودیت حافظه و CPU**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
docker run -it --memory="512m" --cpus="1" ubuntu:22.04 /bin/bash
```

</div>


### **مشاهده فرآیندهای داخل کانتینر**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
ps aux
```

</div>


### **بررسی مستقیم cgroups در سیستم لینوکس**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
cat /proc/self/cgroup
```

</div>


این دستور cgroupهایی را نشان می‌دهد که Shell فعلی عضو آن‌هاست.

### **بررسی محدودیت حافظه cgroup**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
cat /sys/fs/cgroup/memory/memory.limit_in_bytes 2>/dev/null
```

</div>


### **بررسی Network Namespace**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
ip link
```

</div>


### **خروج از کانتینر**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
exit
```

</div>


### **مشاهده کانتینرهایی که به دلیل محدودیت حافظه متوقف شده‌اند**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
docker ps -a
```

</div>


### **بررسی اطلاعات خروج کانتینر**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
docker inspect <container-id> | grep -i oom
```

</div>


## **۱۲. توضیح YAML در Kubernetes**

برای تعریف کانتینرها الزاماً نیازی به YAML نیست.

اما در Kubernetes، تنظیمات بخش `resources` در Manifest مربوط به Pod توسط kubelet به تنظیمات واقعی cgroup تبدیل می‌شوند.

اینجاست که Namespaces و cgroups با تعاریف Kubernetes ارتباط پیدا می‌کنند.

### **نمونه YAML**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
apiVersion: v1
kind: Pod
metadata:
  name: resource-demo
spec:
  containers:
 - name: app
   image: nginx:1.25.2-alpine
   resources:
  requests:
 cpu: "0.5"
 memory: "256Mi"
  limits:
 cpu: "1"
 memory: "512Mi"
```

</div>


### **توضیح خط به خط**

**requests.cpu و requests.memory**

این مقادیر نشان‌دهنده منابع موردنیاز و درخواست‌شده توسط کانتینر هستند.

Kubernetes از این اطلاعات برای زمان‌بندی Pod روی Node مناسب استفاده می‌کند.

در نتیجه، Scheduler تلاش می‌کند Pod را روی Nodeای قرار دهد که ظرفیت کافی برای تأمین درخواست‌های آن داشته باشد.

**limits.cpu**

این مقدار سقف سخت مصرف CPU را مشخص می‌کند.

این محدودیت توسط Completely Fair Scheduler یا CFS اعمال می‌شود.

اگر فرآیند بخواهد بیشتر از حد تعیین‌شده CPU مصرف کند، زمان اجرای آن محدود یا Throttle می‌شود.

**limits.memory**

این مقدار حداکثر حافظه قابل استفاده را مشخص می‌کند.

این محدودیت توسط Memory cgroup اعمال می‌شود.

عبور از این محدودیت می‌تواند باعث فعال شدن OOM Killer و خروج کانتینر با کد 137 شود.

**یک قانون ساده برای به خاطر سپردن**

requests

از شما در برابر همسایه‌های پرمصرف محافظت می‌کند.

limits

از همسایه‌های شما در برابر مصرف بیش از حد منابع توسط شما محافظت می‌کند.

در Kubernetes معمولاً بهتر است برای هر دو مورد requests و limits تعیین کنید.

## **۱۳. نکات محیط Production**

وقتی از اجرای یک کانتینر ساده به اجرای تعداد زیادی کانتینر در محیط Production می‌رسیم، باید به نکات زیر توجه کنیم.

### **۱. همیشه Memory Limit تعیین کنید**

اگر یک کانتینر دچار Memory Leak شود و محدودیت حافظه نداشته باشد، ممکن است تمام حافظه Node را مصرف کند و فرآیندهای حیاتی سیستم را از کار بیندازد.

تعیین Memory Limit به کرنل اجازه می‌دهد قبل از گسترش مشکل، مصرف حافظه را کنترل کند.

### **۲. برنامه را با کاربر غیر Root اجرا کنید**

با وجود ایزوله بودن کانتینرها، اگر مهاجم بتواند از محیط Namespace خارج شود، ممکن است روی Node میزبان دسترسی Root پیدا کند.

بنابراین:

- یک کاربر اختصاصی غیر Root در Image ایجاد کنید.
- از فایل‌سیستم Root فقط‌خواندنی استفاده کنید.

### **۳. نسخه Image را ثابت نگه دارید (Pin Image Tags)**

هرگز از تگ `latest` استفاده نکنید.

برای مثال، اگر از `nginx:latest` استفاده کنید، ممکن است فردا نسخه جدیدی دانلود شود که باعث خراب شدن برنامه شما شود.

به‌جای آن از نسخه مشخص استفاده کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
nginx:1.25.2-alpine
```

</div>


در محیط‌های حرفه‌ای بهتر است Imageها را با Digest تغییرناپذیر نیز مشخص کنید.

### **۴. محدودیت CPU را با دقت تنظیم کنید**

محدودیت شدید CPU ممکن است باعث CFS Throttling و افزایش ناگهانی تأخیر پاسخ‌ها شود.

قبل از تعیین محدودیت، میزان مصرف واقعی برنامه را اندازه‌گیری کنید.

### **۵. اطلاعات پایدار را داخل کانتینر ذخیره نکنید**

کانتینر ذاتاً موقتی است.

برای اطلاعاتی که باید بعد از Restart باقی بمانند، از Volume استفاده کنید.

### **۶. تفاوت Requests و Limits را درک کنید**

در محیط Production:

- Requests برای برنامه شما ظرفیت موردنیاز را در زمان زمان‌بندی مشخص می‌کند.
- Limits سقف مصرف منابع را تعیین می‌کند تا برنامه شما به همسایه‌هایش آسیب نزند.

این مقادیر باید بر اساس ظرفیت مورد انتظار و فضای اطمینان منابع تنظیم شوند.

## **۱۴. چه زمانی از کانتینر استفاده کنیم و چه زمانی نکنیم؟**

### **موارد مناسب برای استفاده از کانتینر**

- معماری Microservices
- نیاز به رفتار یکسان در محیط‌های Development، Staging و Production
- اجرای تعداد زیادی برنامه روی یک سرور با استفاده بهینه از منابع

### **موارد نامناسب برای استفاده از کانتینر**

در شرایط زیر استفاده از VM ممکن است انتخاب بهتری باشد:

- برنامه به جداسازی سخت‌افزاری بسیار قوی نیاز دارد.
- برنامه به Kernel Module اختصاصی نیاز دارد.
- برنامه به نسخه مشخصی از کرنل نیاز دارد؛ مثلاً یک تجهیزات تخصصی شبکه.

دلیل این است که کانتینر از کرنل میزبان استفاده می‌کند.

## **۱۵. ملاحظات عملکرد و امنیت (Performance and Security)**

### **عملکرد (Performance)**

کانتینرها در مقایسه با اجرای مستقیم روی سخت‌افزار، سربار عملکردی بسیار کمی دارند؛ زیرا مستقیماً از کرنل میزبان استفاده می‌کنند.

اما اگر محدودیت‌های سخت CPU اعمال شوند، Linux CFS ممکن است اجرای فرآیند را محدود کند.

این موضوع می‌تواند باعث افزایش ناگهانی زمان پاسخ شود.

بنابراین محدودیت‌ها باید بر اساس بار کاری واقعی تنظیم شوند.

### **امنیت (Security)**

کانتینرها به‌صورت پیش‌فرض یک مرز امنیتی کاملاً مقاوم نیستند.

اگر مهاجم بتواند از Namespace خارج شود (Container Breakout)، ممکن است به میزبان دسترسی پیدا کند.

برای کاهش ریسک:

- از فایل‌سیستم فقط‌خواندنی استفاده کنید.
- تا حد امکان Linux Capabilities غیرضروری را حذف کنید.
- از Rootless Build استفاده کنید.
- جداسازی Namespace و محدودیت منابع را در سطح کلاستر اعمال کنید.

این موضوع در ماژول ۷، یعنی Security، با جزئیات بیشتری بررسی خواهد شد.

## **۱۶. بهترین روش‌ها (Best Practices)**

1. برای تمام کانتینرها محدودیت CPU و حافظه تعیین کنید.
2. فرآیندهای برنامه را با کاربر غیر Root و حداقل دسترسی‌های لازم اجرا کنید.
3. نسخه Image را ثابت یا Digest آن را مشخص کنید؛ هرگز از `latest` استفاده نکنید.
4. برای اطلاعاتی که باید باقی بمانند از Volume استفاده کنید.
5. Imageها را کوچک نگه دارید:
   - استفاده از Base Image حداقلی
   - استفاده از Multi-stage Build
   - حذف Packageهای غیرضروری
6. مقادیر Requests (منابع موردنیاز) و Limits (سقف مصرف) را با دقت تعیین کرده و در زمان بارگذاری سیستم بررسی کنید.
7. ترجیحاً Root Filesystem را Read-only کنید و تمام Capabilities را حذف کنید؛ سپس فقط موارد موردنیاز را مجدداً اضافه کنید.
8. رمزهای عبور و اطلاعات محرمانه را داخل Image ذخیره نکنید. آن‌ها را از طریق Secrets به برنامه تزریق کنید. (موضوع ماژول ۶)

## **۱۷. اشتباهات رایج (Common Mistakes)**

| اشتباه                                 | دلیل وقوع                        | روش جلوگیری                                                                     |
| -------------------------------------- | -------------------------------- | ------------------------------------------------------------------------------- |
| اجرای کانتینر با Root                  | راحتی و تنظیم پیش‌فرض Base Image | ایجاد کاربر غیر Root، استفاده از USER در Dockerfile و حذف Capabilities غیرضروری |
| تعیین نکردن محدودیت منابع              | فراموشی یا نگرانی از Throttling  | همیشه resources.limits را تنظیم کنید و از مقادیر اندازه‌گیری‌شده شروع کنید      |
| ذخیره اطلاعات داخل کانتینر             | درک نکردن موقتی بودن کانتینر     | استفاده از Volume یا Persistent Volume                                          |
| استفاده از تگ latest                   | سرعت در توسعه و انتشار           | استفاده از نسخه مشخص و سپس انتشار با Digest                                     |
| در نظر گرفتن کانتینر به‌عنوان VM       | اشتباه گرفتن مدل‌های جداسازی     | به خاطر داشته باشید کرنل مشترک است و فرضیات امنیتی متفاوت هستند                 |
| تعیین کورکورانه محدودیت بسیار زیاد CPU | تلاش برای جلوگیری از Throttling  | مصرف واقعی را اندازه‌گیری و Requests و Limits را متناسب تنظیم کنید              |

## **۱۸. عیب‌یابی (Troubleshooting)**

### **مشکل اول: کانتینر بلافاصله با کد خروج 137 متوقف می‌شود**

OOMKilled

**علت:**

کرنل لینوکس فرآیند را متوقف کرده است، زیرا مصرف حافظه آن از محدودیت تعیین‌شده توسط Memory cgroup بیشتر شده است.

**راه‌حل:**

- محدودیت حافظه کانتینر یا Pod را افزایش دهید.
- یا Memory Leak را در کد برنامه برطرف کنید.

### **مراحل تشخیص مشکل**

مشاهده تمام کانتینرها، حتی کانتینرهای متوقف‌شده:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
docker ps -a
```

</div>


بررسی وضعیت OOM یک کانتینر مشخص:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
docker inspect <container-id> | grep -i -E "state|oom"
```

</div>


در Kubernetes:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl describe pod <pod-name>

kubectl get pod <pod-name> \
  -o jsonpath='{.status.containerStatuses[0].state}'
```

</div>


### **سایر مشکلات رایج**

| مشکل                         | علت احتمالی                                                                                             |
| ---------------------------- | ------------------------------------------------------------------------------------------------------- |
| CrashLoopBackOff             | فرآیند بلافاصله خارج می‌شود؛ معمولاً به دلیل تنظیمات ناقص یا شکست در شروع برنامه. لاگ‌ها را بررسی کنید. |
| تأخیر زیاد تحت محدودیت CPU   | CFS Throttling. محدودیت CPU را افزایش دهید یا CPU بیشتری درخواست کنید.                                  |
| عدم مشاهده فرآیندهای میزبان  | رفتار طبیعی PID Namespace است.                                                                          |
| Permission denied هنگام شروع | معمولاً مشکل دسترسی کاربر یا نداشتن Device/Capability موردنیاز است.                                     |

## **۱۹. سؤالات مصاحبه (Interview Questions)**

در مصاحبه باید دقیق و همراه با مثال پاسخ دهید.

**سؤال ۱: تفاوت کانتینر و ماشین مجازی چیست؟**

پاسخ:

ماشین مجازی سخت‌افزار را مجازی‌سازی می‌کند و یک سیستم‌عامل کامل با کرنل مستقل اجرا می‌کند.

اما کانتینر از کرنل میزبان استفاده می‌کند و برای جداسازی از قابلیت‌های لینوکس مانند Namespaces و محدودسازی منابع از cgroups استفاده می‌کند.

پاسخ اشتباه رایج:

«کانتینر فقط یک VM کوچک‌تر است.»

این پاسخ تفاوت اصلی یعنی استفاده از کرنل مشترک را بیان نمی‌کند.

**سؤال ۲: اگر کانتینرها از یک کرنل مشترک استفاده می‌کنند، چگونه فرآیندها را از هم جدا می‌کنند؟**

پاسخ:

با استفاده از Linux Namespaces.

انواعی مانند PID، NET و MNT مشخص می‌کنند هر فرآیند چه منابعی را می‌تواند مشاهده کند.

در نتیجه هر فرآیند تصور می‌کند تنها فرآیند سیستم است.

**سؤال ۳: کانتینر OOMKilled چیست و کدام قابلیت کرنل مسئول آن است؟**

پاسخ:

کانتینری است که تلاش کرده بیش از حافظه مجاز مصرف کند.

قابلیت cgroups در کرنل لینوکس محدودیت حافظه را اعمال می‌کند و در صورت عبور از آن، OOM Killer فرآیند را متوقف می‌کند.

**سؤال ۴: آیا Kubernetes مستقیماً کانتینرها را اجرا می‌کند؟**

پاسخ:

خیر.

kubelet با یک پیاده‌سازی CRI مانند containerd یا CRI-O ارتباط برقرار می‌کند.

Runtime فراخوانی‌های لازم به کرنل را برای ایجاد Namespaceها و cgroups انجام می‌دهد.

**سؤال ۵: چه انواعی از Namespace را می‌شناسید و هرکدام چه چیزی را جدا می‌کنند؟**

پاسخ:

- PID: فرآیندها
- NET: پشته شبکه
- MNT: نقاط Mount
- UTS: نام میزبان
- IPC: ارتباط بین فرآیندها
- USER: شناسه کاربران و گروه‌ها

**سؤال ۶: آیا کانتینرها به‌صورت پیش‌فرض مرز امنیتی قدرتمندی دارند؟**

پاسخ:

خیر.

کانتینرها جداسازی در سطح سیستم‌عامل ارائه می‌دهند، نه یک مرز امنیتی کاملاً مقاوم.

خروج از Namespace ممکن است دسترسی به میزبان را فراهم کند؛ بنابراین باید از چندین لایه امنیتی استفاده کرد.

## **۲۰. سؤالات سناریومحور (Scenario Questions)**

### **سناریو اول: مصرف بیش از حد CPU**

فرض کنید دو کانتینر روی یک Node اجرا می‌شوند.

کانتینر A صددرصد CPU را مصرف می‌کند و کانتینر B دیگر پاسخ‌گو نیست.

**سؤال:** چرا این اتفاق افتاده و چطور آن را برطرف می‌کنید؟

پاسخ:

احتمالاً کانتینر A محدودیت CPU در cgroup ندارد و تمام منابع CPU در دسترس Node را مصرف کرده است.

باید برای آن CPU Request و Limit تعیین کنیم تا زمان‌بند کرنل، مصرف CPU آن را محدود کند و منابع کافی برای کانتینر B باقی بماند.

### **سناریو دوم: پروژه کوچک ــ کانتینر پرمصرف منابع (Resource Hog)**

هدف این تمرین اثبات رفتار OOM است.

**مرحله اول: اجرای کانتینر بدون محدودیت حافظه**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
docker run -it ubuntu:22.04 /bin/bash
```

</div>


داخل کانتینر دستور زیر را اجرا کنید:

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
yes > /dev/null
```

</div>


مصرف CPU را مشاهده کنید.

این دستور به‌طور مداوم خروجی تولید می‌کند و آن را دور می‌ریزد؛ بنابراین CPU را به‌شدت درگیر می‌کند.

**مرحله دوم: توقف کانتینر و اجرای مجدد با محدودیت حافظه**

<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
docker run -it --memory="100m" ubuntu:22.04 /bin/bash
```

</div>


داخل کانتینر دستوری اجرا کنید که مقدار زیادی RAM تخصیص دهد.

مشاهده کنید که کانتینر بدون محدودیت می‌تواند منابع CPU را تحت فشار قرار دهد، اما کانتینر دارای محدودیت حافظه، به‌محض عبور از 100 مگابایت ممکن است توسط OOM Killer متوقف شود.

## **۲۱. آزمون (Quiz)**

برای بررسی میزان یادگیری، به سؤالات زیر پاسخ دهید.

**سؤال ۱: cgroups چه قابلیتی ارائه می‌دهند؟**

- A) جداسازی شبکه
- B) محاسبه و محدود کردن منابع CPU، حافظه و I/O
- C) قالب Image کانتینر
- D) یک کرنل سیستم‌عامل جداگانه

**سؤال ۲: کدام عبارت درباره کانتینرها صحیح است؟**

- A) کانتینرها کرنل مستقل دارند.
- B) کانتینرها از کرنل لینوکس میزبان استفاده می‌کنند.
- C) کانتینرها به Hypervisor نیاز دارند.
- D) کانتینرها نمی‌توانند روی لینوکس اجرا شوند.

**سؤال ۳: کدام قابلیت کرنل محدودیت حافظه را اعمال کرده و باعث فعال شدن OOM Killer می‌شود؟**

- A) Namespaces
- B) cgroups
- C) iptables
- D) SELinux

**سؤال ۴: PID Namespace به فرآیند داخل کانتینر اجازه می‌دهد تصور کند شناسه PID آن چند است؟**

- A) 0
- B) 1
- C) 42
- D) 65535

**سؤال ۵: kubelet در واقع به Runtime چه دستوری می‌دهد؟**

- A) کامپایل برنامه
- B) اجرای یک Container Image از طریق CRI
- C) نصب Hypervisor
- D) ایجاد ماشین مجازی

پاسخ‌های صحیح

| سؤال | پاسخ |
| ---- | ---- |
| ۱    | B    |
| ۲    | B    |
| ۳    | B    |
| ۴    | B    |
| ۵    | B    |

## **۲۲. مرور درس (Revision)**

### **مرور یک‌دقیقه‌ای**

- کانتینر یک فرآیند استاندارد لینوکس است.
- Namespaces مشخص می‌کنند فرآیند چه چیزهایی را می‌تواند ببیند.
- cgroups مشخص می‌کنند فرآیند چه مقدار منابع می‌تواند مصرف کند.
- Kubernetes خودش کانتینرها را اجرا نمی‌کند؛ بلکه به Container Runtime دستور می‌دهد و Runtime از کرنل لینوکس برای ایجاد Namespaces و cgroups استفاده می‌کند.
- کانتینر ماشین مجازی نیست؛ کانتینر از کرنل میزبان استفاده می‌کند، اما VM کرنل مستقل دارد.

### **روش ساده برای به خاطر سپردن**

**Namespace = چشم‌بند (Blindfold)**

جداسازی و مخفی کردن منابع از دید فرآیند

**cgroup = قلاده (Leash)**

محدود کردن میزان مصرف منابع

### **نکات کلیدی**

- Container = Process + Namespace + cgroup
- عبور از محدودیت حافظه cgroup باعث فعال شدن OOM Killer می‌شود (کد خروج 137).
- محدودیت CPU توسط Completely Fair Scheduler یا CFS اعمال می‌شود.

## **۲۳. برگه تقلب (Cheat Sheet)**

| دستور یا مفهوم                          | کاربرد                                                                                       |
| --------------------------------------- | -------------------------------------------------------------------------------------------- |
| `docker run -it --memory="512m" ubuntu` | اجرای کانتینر با محدودیت RAM برابر 512 مگابایت                                               |
| `docker run -it --cpus="1" ubuntu`      | اجرای کانتینر با محدودیت یک CPU                                                              |
| `ps aux`                                | نمایش فرآیندهای در حال اجرا؛ داخل کانتینر فقط PIDهای قابل مشاهده همان کانتینر را نشان می‌دهد |
| `OOMKilled (exit 137)`                  | کرنل به دلیل عبور از محدودیت حافظه cgroup فرآیند را متوقف کرده است                           |
| `/proc/self/cgroup`                     | نمایش cgroupهایی که فرآیند فعلی عضو آن‌هاست                                                  |
| `kubectl run / Pod resources`           | روش تعریف Requests و Limits در Kubernetes که توسط kubelet به cgroups تبدیل می‌شوند           |

## **۲۴. منابع (References)**

برای مطالعه بیشتر:

1. مستندات Kubernetes درباره Containers
2. مستندات Kubernetes درباره مدیریت منابع Pod و Container
3. راهنمای لینوکس `unshare(2)`
4. راهنمای لینوکس `namespaces(7)`
5. راهنمای لینوکس `cgroups(7)`
6. مستندات Docker
7. مستندات containerd
8. مستندات CRI-O

## **۲۵. درس‌های مرتبط (Related Lessons)**

این درس با بخش‌های زیر از دوره ارتباط دارد:

\- **ماژول 03: Workloads**

- مفهوم Pod و دلیل اینکه چرا Pod کوچک‌ترین واحد قابل زمان‌بندی در Kubernetes است، نه خود Container.

\- **ماژول 06: Configuration**

- Resource Requests و Limits و نحوه ارتباط Namespaces و cgroups با تنظیمات منابع Kubernetes.

\- **ماژول 07: Security**

- امنیت Image و اجرای ایمن کانتینرها با کاربر غیر Root.

\- **ماژول 13: Troubleshooting**

- عیب‌یابی Workloadها و تشخیص مشکلات OOMKilled و مصرف منابع.

## **۲۶. درس بعدی (Coming Next)**

حالا که با اجزای اصلی و سطح پایین کانتینرها آشنا شده‌اید، در درس بعدی یک سطح بالاتر می‌رویم.

موضوع درس بعدی:

**Container Orchestration یا هماهنگ‌سازی کانتینرها**

در درس بعد بررسی خواهیم کرد:

- Container Orchestration چیست؟
- چرا مدیریت دستی ده‌ها کانتینر به‌مرور دشوار و غیرقابل مدیریت می‌شود؟
- Kubernetes برای حل چه مشکلاتی طراحی شده است؟

مفهوم اصلی این درس:

`Container = Process + Isolation + Limits`

این مفهوم پایه درک تمام مباحث بعدی Kubernetes خواهد بود.

**پیشنهاد برای یادگیری:** قبل از رفتن به درس دوم، حتماً تفاوت `Namespace` و `cgroups` را با اجرای یک کانتینر Docker و بررسی PID و محدودیت حافظه آن عملاً آزمایش کن.
</div>

<!-- mdindex-back-start -->
[⬅ بازگشت به فهرست](index.md)
<!-- mdindex-back-end -->
