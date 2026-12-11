






---
title: Lesson 2 - Namespaces and Contexts
module: 01 Fundamentals
lesson: 2
status: Complete
tags: [kubernetes, fundamentals, namespaces, contexts, resourcequotas, limitrange, kubeconfig, multi-tenancy]
---

# Lesson 23 - Namespaces and Contexts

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

- Explain what a Namespace is and how it provides logical isolation.
- Use ResourceQuotas to prevent teams from consuming all cluster resources.
- Describe what a Context is and how to use kubeconfig to switch between Namespaces effortlessly.
- Explain how the API Server's Admission Controller enforces quotas.

## Prerequisites

- Completion of Lessons 1 through 22.
- A running kind cluster.
- kubectl installed and configured.

## Real-world Motivation

### The Noisy Neighbor & The Messy Desk

Imagine a cluster with 100 microservices, all deployed to the default namespace.

- When you run `kubectl get pods`, you see a massive list of 100 pods. You can't tell which belongs to the frontend team and which belongs to the billing team.
- The data-science team deploys a massive machine learning job that accidentally consumes 100% of the cluster's CPU. The frontend team's web servers crash because there are no resources left.

### Why This Exists

Kubernetes needed a way to support multi-tenancy within a single cluster. Namespaces allow you to group resources logically. ResourceQuotas ensure that one team cannot starve another team of resources. Contexts allow engineers to switch their focus to a specific namespace so they don't accidentally run a command in the wrong environment.

### Real Company Examples

**SaaS Companies:** Many SaaS companies provide a dedicated Namespace to each of their enterprise customers. Customer A gets namespace `tenant-a`, Customer B gets `tenant-b`. They apply a ResourceQuota so Customer A can only use 10 CPUs. They apply strict RBAC so Customer A's users can't even view `tenant-b`. This allows them to run 100 customers on one large cluster cheaply, instead of buying 100 small clusters.

## Core Concepts

### Explain Like I'm 12

Imagine a big office building. The building is the Cluster. A Namespace is a floor in the building. The frontend team gets the 1st floor, the backend team gets the 2nd floor. They can't see each other's desks (Pods). A ResourceQuota is the building manager telling each floor, "You are only allowed to use 100 amps of electricity. If you try to plug in too many computers, your circuit breaker trips." A Context is your keycard. It is programmed to take the elevator straight to your floor automatically, so you don't have to press the button every morning.

### Explain Like I'm a Junior Engineer

A Namespace is a way to group resources in Kubernetes. You can have a Pod named `api-server` in the `dev` namespace, and another Pod named `api-server` in the `prod` namespace, and they won't conflict.

A ResourceQuota is a policy applied to a Namespace that limits the total amount of CPU or RAM.

A Context is a setting in your kubeconfig file that changes your default namespace, so you don't have to type `-n dev` on every single command.

### Explain Technically

- **Namespace:** A core Kubernetes object. When you run `kubectl get pods`, the API Server filters by the namespace in your current context.
- **ResourceQuota:** Enforced by the ResourceQuota admission controller. When a Pod is created, the API Server intercepts it and checks if adding its requests would exceed the namespace's quota. If so, the API Server rejects the request with a 403 Forbidden.
- **Context:** A tuple of (Cluster, User, Namespace) stored in the kubeconfig file. `kubectl config use-context <name>` changes the current tuple.

### How Kubernetes Implements It Internally

Namespaces are just a string in the `metadata.namespace` field. The ResourceQuotaController runs in the background, continuously checking resource usage against quotas, but the hard enforcement happens synchronously at the API Server's admission phase during object creation.

### Why Kubernetes Was Designed That Way

Kubernetes was designed to support multi-tenancy. Namespaces allow multiple teams or environments to share a single cluster. ResourceQuotas ensure fair resource allocation. Contexts make it easy for engineers to work in the correct namespace without accidental cross-namespace operations.

## Architecture







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
[ Cluster ]
   |
   +---> [ Namespace: team-a ] (Quota: 2 CPU)
   |       +-> [ Pod 1 (Req: 1 CPU) ]
   |       +-> [ Pod 2 (Req: 1 CPU) ]
   |       +-> [ Pod 3 (Req: 1 CPU) ] ---> API Server: "Forbidden! Quota Exceeded!"
   |
   +---> [ Namespace: team-b ] (Quota: 5 CPU)
  +-> [ Pod 1 (Req: 2 CPU) ]
```

</div>











### Terminology

| Term | Definition |
|------|------------|
| Namespace | A logical cluster partition used to group and isolate resources. |
| ResourceQuota | An object that limits the total resource consumption in a namespace. |
| LimitRange | An object that sets min/max/default resource limits for individual pods. |
| Context | A kubeconfig entry linking a user to a cluster and namespace. |

### How It Works Internally

1. You create a Namespace named `team-alpha`.
2. You create a ResourceQuota in `team-alpha` limiting CPU to 1 core.
3. You run `kubectl create namespace team-alpha` and `kubectl apply -f quota.yaml`.
4. You create a Pod in `team-alpha` requesting 500m CPU.
5. The API Server's Admission Controller checks the quota: 500m (existing) + 500m (new) = 1000m (1 core). This is exactly the limit. The Pod is allowed.
6. You create a second Pod requesting 1 CPU.
7. The Admission Controller checks: 500m (existing) + 1000m (new) = 1500m. This exceeds the 1000m limit.
8. The API Server instantly returns 403 Forbidden: exceeded quota. The Pod is never saved to etcd.

### Step-by-Step Workflow

1. Admin creates a Namespace.
2. Admin creates a ResourceQuota for that Namespace.
3. Admin creates a Context pointing to that Namespace.
4. Developer switches to the Context.
5. Developer deploys Pods. If they exceed the quota, the API Server rejects them.

### Lifecycle

| State | Description |
|-------|-------------|
| Creation | Namespace is created. It exists forever until explicitly deleted. |
| Deletion | Deleting a namespace deletes all resources inside it. This is extremely dangerous. |
| Quota Enforcement | Active continuously. If a quota is lowered below current usage, existing pods are not killed, but no new pods can be created. |

### Resource Namespacing

| Resource Type | Namespaced? | Example |
|---------------|-------------|---------|
| Pods | Yes | `kubectl get pods -n default` |
| Services | Yes | `kubectl get svc -n kube-system` |
| Deployments | Yes | `kubectl get deploy -n prod` |
| Nodes | No | `kubectl get nodes` (Cluster-scoped) |
| PersistentVolumes | No | `kubectl get pv` (Cluster-scoped) |
| StorageClasses | No | `kubectl get sc` (Cluster-scoped) |

### Common Myths

| Myth | Fact |
|------|------|
| "Namespaces provide network isolation." | False. Namespaces are a logical grouping, not a network boundary. By default, Pod A in Namespace X can ping Pod B in Namespace Y. You need a NetworkPolicy to create a network boundary. |
| "ResourceQuotas limit how much CPU a Pod can use." | False. Quotas limit the sum of requests in a namespace. To limit an individual Pod's CPU usage, you use `resources.limits`. |

## ASCII Diagrams

Mental Model: A Namespace is a room in a house. A ResourceQuota is the circuit breaker for that room. A Context is your habit of always walking into the living room first when you get home.







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
[ kubectl config use-context alpha-context ]
   |
   v (Sets default namespace to team-alpha)
[ kubectl get pods ] -> (Queries API Server for team-alpha pods only)
```

</div>











## Hands-on

### Objective

Create a Namespace, lock it down with a ResourceQuota, set up a Context, and then try to exceed the quota.

### Step 1: Create a Namespace and Context







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl create namespace team-alpha

kubectl config set-context alpha-context --namespace=team-alpha --cluster=kind-$(kind get clusters) --user=kind-$(kind get clusters)
kubectl config use-context alpha-context
```

</div>











Verify it worked:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl config current-context
kubectl get pods
```

</div>











(It should say `alpha-context` and `No resources found in team-alpha namespace.`)

### Step 2: Apply a ResourceQuota

Create `quota.yaml`:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```yaml
apiVersion: v1
kind: ResourceQuota
metadata:
  name: compute-quota
  namespace: team-alpha
spec:
  hard:
 requests.cpu: "1"
 requests.memory: 1Gi
 limits.cpu: "2"
 limits.memory: 2Gi
```

</div>











**Field Explanation:**

- `hard`: The hard limits for the namespace.
- `requests.cpu`: The sum of all Pod CPU requests in this namespace cannot exceed 1 core.

Apply it:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl apply -f quota.yaml
```

</div>











### Step 3: Test the Quota (The Good)

Deploy a Pod that requests 500m (half a CPU):







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl run good-pod --image=nginx:alpine --requests="cpu=500m,memory=256Mi" --limits="cpu=1,memory=512Mi"
```

</div>











Verify it's running:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl get pods
```

</div>











### Step 4: Break Things on Purpose

Try to deploy a second Pod that requests 1 full CPU:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl run bad-pod --image=nginx:alpine --requests="cpu=1,memory=256Mi" --limits="cpu=1,memory=512Mi"
```

</div>











**Your Task:**

- What happened when you tried to run the `bad-pod` command? Did it give you an error in the terminal immediately, or did it hang?
- Run `kubectl get pods`. Does `bad-pod` exist in the namespace?
- Based on the theory of Admission Controllers, at what exact point did Kubernetes reject this Pod, and why?

(Answer: 1. It gave an error immediately: `Error from server (Forbidden): pods "bad-pod" is forbidden: exceeded quota`. 2. No, it does not exist. 3. It was rejected at the API Server's Admission Control phase. The request was never saved to etcd, so the Scheduler and Kubelet never saw it).

### Step 5: Cleanup







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl config use-context kind-$(kind get clusters)
kubectl delete namespace team-alpha
kubectl config delete-context alpha-context
```

</div>











## Commands







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
# Creates a namespace
kubectl create namespace <name>

# Creates a context
kubectl config set-context <name> --namespace=<ns> --cluster=<cluster> --user=<user>

# Switches active context
kubectl config use-context <name>

# Shows current context
kubectl config current-context

# Shows resource usage vs limits for a namespace
kubectl describe quota -n <ns>

# Lists all namespaces
kubectl get ns

# Lists all contexts
kubectl config get-contexts
```

</div>











## YAML Explanation







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```yaml
apiVersion: v1
kind: ResourceQuota
metadata:
  name: compute-quota
  namespace: team-alpha
spec:
  hard:
 requests.cpu: "1"
 requests.memory: 1Gi
 limits.cpu: "2"
 limits.memory: 2Gi
```

</div>











### Field-by-Field Explanation

- `metadata.namespace`: The namespace this quota applies to.
- `spec.hard`: The hard limits for the namespace.
- `requests.cpu`: Maximum total CPU requests across all Pods.
- `requests.memory`: Maximum total memory requests across all Pods.
- `limits.cpu`: Maximum total CPU limits across all Pods.
- `limits.memory`: Maximum total memory limits across all Pods.

## Production Notes

- **Never use `default`:** Always create specific namespaces for applications and teams.
- **Always use ResourceQuotas:** In a multi-tenant cluster, never leave a namespace without a quota. One runaway pod can crash the cluster.
- **Use LimitRanges:** If a namespace has a ResourceQuota, Pods must specify CPU/Memory requests. A LimitRange can automatically inject default requests so developers don't have to specify them on every single Pod.
- **Protect the Namespace:** Use RBAC to prevent developers from deleting namespaces.

### When to Use / When NOT to Use

**Use Namespaces when:**

- To separate environments (Dev, Staging, Prod) in the same cluster.
- To separate teams (Frontend, Backend, Data).
- To apply different ResourceQuotas and RBAC policies to different groups.

**Avoid Namespaces when:**

- Do not use Namespaces to separate different customers if they require strict physical isolation. Use separate clusters.
- Do not use Namespaces for applications that need to talk to each other with zero network policy friction (though NetworkPolicies can allow cross-namespace traffic, it adds complexity).

### Performance and Security Considerations

**Performance:** Namespaces have negligible performance impact. They are just string prefixes in etcd. However, having 5,000+ namespaces can slightly slow down API Server list operations if not filtered properly.

**Security:** Namespaces are the primary boundary for RBAC. You can restrict a user to only see resources in their namespace. However, they are not a network security boundary by default.

## Best Practices

- Always create specific namespaces.
- Always use ResourceQuotas.
- Use LimitRanges for default requests.
- Protect namespaces with RBAC.
- Use Contexts to switch namespaces.
- Never delete production namespaces.

## Common Mistakes

| Mistake | Why It Happens | How to Avoid It |
|---------|----------------|-----------------|
| `kubectl delete namespace prod` | Accidental deletion | Always double-check your context before destructive commands |
| Forgetting `-n` | Not in correct context | Use Contexts to set default namespace |
| Assuming network isolation | Namespaces don't isolate network | Use Network Policies for network isolation |
| Not using ResourceQuotas | One team starves others | Always apply ResourceQuotas in multi-tenant clusters |

## Troubleshooting

**Symptom: `Error from server (Forbidden): exceeded quota`**

Cause: Pod requests exceed namespace quota.







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl describe quota -n <namespace>
```

</div>











Fix: Either increase the namespace quota, or lower the requests on your new Deployment.

**Symptom: Pod not showing up in `kubectl get pods`**

Cause: Wrong context or namespace.







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl config current-context
kubectl get pods -n <namespace>
```

</div>











Fix: Switch to the correct context with `kubectl config use-context <name>`.

**Symptom: Namespace deletion hangs**

Cause: Resources still exist in the namespace.







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```bash
kubectl get all -n <namespace>
```

</div>











Fix: Delete all resources in the namespace first, then delete the namespace.

## Interview Questions

**Q: What is a Kubernetes Namespace?**

A: A logical partition within a Kubernetes cluster used to group and isolate resources. It allows multiple teams or environments to share a single cluster without interfering with each other.

**Q: Name three Kubernetes resources that are NOT namespaced.**

A: Nodes, PersistentVolumes, and StorageClasses. These are cluster-scoped.

**Q: At what phase does Kubernetes enforce ResourceQuotas?**

A: At the API Server's Admission Control phase. The request is rejected before it is saved to etcd, ensuring the cluster state never exceeds the quota.

**Q: What happens if you create a Pod in a namespace with a ResourceQuota, but you don't specify `resources.requests`?**

A: The API Server rejects it. If a quota is active, all pods in that namespace must explicitly specify requests so the quota controller can calculate the total usage.

**Q: You want to give a developer access to a cluster, but you only want them to see the dev namespace. How do you achieve this?**

A: I would use a combination of Namespaces, Contexts, and RBAC. I would create a dev namespace. I would create a Role scoped to the dev namespace allowing them to get, list, create resources. I would create a RoleBinding attaching that Role to the developer's user account. Finally, I would provide them a kubeconfig with a Context defaulting to the dev namespace.

**Q: Namespaces provide network isolation by default. True or False?**

A: False. Use Network Policies for network isolation.

**Q: Deleting a namespace deletes all resources inside it. True or False?**

A: True.

## Scenario Questions

**Scenario 1:** You need to separate Dev, Staging, and Prod environments in the same cluster. How do you structure this?

A: I would create three namespaces: `dev`, `staging`, and `prod`. I would apply ResourceQuotas to each namespace. I would create Contexts for each namespace. I would use RBAC to restrict access (developers can only access `dev`, SREs can access all).

**Scenario 2:** A developer says their Pod is being rejected with "exceeded quota". How do you diagnose?

A: I would run `kubectl describe quota -n <namespace>` to see the Used vs Hard columns. I would check if the Used CPU is equal to the Hard limit. I would then check the Pod's resource requests.

**Scenario 3 (Mini Project - The LimitRange):**

Create a namespace named `limits-test`. Create a LimitRange object that sets a default CPU request of 100m and a default CPU limit of 500m for any Pod that doesn't specify resources. Deploy an Nginx Pod without specifying any resources. Run `kubectl describe pod <name>` and verify that Kubernetes automatically injected the default CPU request and limit.

## Quiz

1. What is a Namespace?
   - A. A physical cluster
   - B. A logical partition within a cluster
   - C. A type of Pod
   - D. A network policy

2. What does a ResourceQuota limit?
   - A. Individual Pod CPU usage
   - B. Total resource consumption in a namespace
   - C. Network traffic
   - D. Storage usage

3. What is a Context?
   - A. A Pod configuration
   - B. A kubeconfig entry linking user, cluster, and namespace
   - C. A NetworkPolicy
   - D. A Service

4. When are ResourceQuotas enforced?
   - A. At the Scheduler
   - B. At the API Server's Admission Control phase
   - C. At the Kubelet
   - D. At the Controller Manager

5. Which resource is NOT namespaced?
   - A. Pods
   - B. Services
   - C. Nodes
   - D. Deployments

Answers: 1-B, 2-B, 3-B, 4-B, 5-C.

## Revision

One-minute revision:

- Namespace = Logical group.
- Context = Default namespace switch.
- ResourceQuota = Total resource limit.
- Exceeded Quota = 403 Forbidden at Admission.

Memory trick:

- **Namespace:** A floor in an office building.
- **ResourceQuota:** The circuit breaker for that floor. Plug in too many heaters, and the breaker trips before the house burns down.
- **Context:** Your keycard. It automatically takes the elevator to your floor.

Key facts:

- Namespace = Logical isolation.
- ResourceQuota = Total limits.
- Context = Namespace switch.
- Admission Controller = Enforcement.
- 403 Forbidden = Quota exceeded.

## Cheat Sheet

| Command | What it does |
|---------|--------------|
| `kubectl create namespace <name>` | Creates a namespace |
| `kubectl config set-context <name> --namespace=<ns> ...` | Creates a context |
| `kubectl config use-context <name>` | Switches active context |
| `kubectl describe quota -n <ns>` | Shows resource usage vs limits for a namespace |
| `kubectl get ns` | Lists all namespaces |

## References

- [Kubernetes Documentation: Namespaces](https://kubernetes.io/docs/concepts/overview/working-with-objects/namespaces/)
- [Kubernetes Documentation: Resource Quotas](https://kubernetes.io/docs/concepts/policy/resource-quotas/)
- [Kubernetes Documentation: LimitRange](https://kubernetes.io/docs/concepts/policy/limit-range/)
- [Kubernetes Documentation: Configure Access to Multiple Clusters](https://kubernetes.io/docs/tasks/access-application-cluster/configure-access-multiple-clusters/)

## Standalone Diagrams

For a larger, reusable view of the concepts above, see these ASCII diagrams:

- [`01-fundamentals-container-anatomy.txt`](../../diagrams/01-fundamentals-container-anatomy.txt)  — 01 Fundamentals Container Anatomy

## Related Lessons

- [Lesson 1 - The Anatomy of a Container](lesson-01-anatomy-of-a-container.md) - containers, namespaces, and cgroups.
- [Lesson 11 - RBAC and Service Accounts](../07-security/lesson-22-rbac-and-service-accounts.md) - API Server security.
- [Lesson 13 - Network Policies](../04-networking/lesson-16-network-policies.md) - network isolation.

## Coming Next

Now that you understand Namespaces and Contexts, the next lesson covers core Kubernetes concepts and vocabulary.
<div dir="rtl" style="text-align: right; font-family: 'B Nazanin', Tahoma, sans-serif;">



# **درس ۲۳ – Namespaceها و Contextها در Kubernetes**

## **فهرست مطالب**

1. اهداف یادگیری
2. پیش‌نیازها
3. انگیزه و کاربرد در دنیای واقعی
4. مفاهیم اصلی
5. معماری
6. نمودارهای ASCII
7. تمرین عملی (Hands-on)
8. دستورات
9. توضیح فایل YAML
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
21. درس بعدی

## **۱. اهداف یادگیری (Learning Objectives)**

در پایان این درس، قادر خواهید بود:

- مفهوم Namespace و نحوه ایجاد جداسازی منطقی منابع را توضیح دهید.
- با استفاده از ResourceQuota مانع مصرف تمام منابع کلاستر توسط یک تیم شوید.
- مفهوم Context را توضیح دهید و از فایل kubeconfig برای جابه‌جایی آسان بین Namespaceها استفاده کنید.
- توضیح دهید که Admission Controller در API Server چگونه محدودیت‌های سهمیه منابع (Quota) را اعمال می‌کند.

## **۲. پیش‌نیازها (Prerequisites)**

- تکمیل درس‌های ۱ تا ۲۲
- داشتن یک کلاستر در حال اجرا از نوع kind
- نصب و پیکربندی kubectl

## **۳. انگیزه و کاربرد در دنیای واقعی (Real-world Motivation)**

### **مشکل همسایه پرمصرف (Noisy Neighbor) و میز شلوغ**

فرض کنید یک کلاستر Kubernetes دارید که ۱۰۰ میکروسرویس مختلف دارد و همه آن‌ها در Namespace پیش‌فرض (`default`) مستقر شده‌اند.

وقتی دستور زیر را اجرا می‌کنید:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl get pods
```

</div>











با فهرست بزرگی از ۱۰۰ Pod مواجه می‌شوید و نمی‌توانید تشخیص دهید کدام Pod متعلق به تیم Frontend و کدام متعلق به تیم Billing است.

از طرف دیگر، تیم Data Science یک پردازش سنگین یادگیری ماشین اجرا می‌کند که به‌اشتباه ۱۰۰ درصد CPU کلاستر را مصرف می‌کند. در نتیجه، سرورهای وب تیم Frontend به دلیل نبود منابع کافی از کار می‌افتند.

### **چرا Namespace و ResourceQuota ایجاد شدند؟**

Kubernetes برای پشتیبانی از چندمستاجری (Multi-tenancy) در یک کلاستر، به راهکاری نیاز داشت.

- **Namespace:** منابع را به‌صورت منطقی گروه‌بندی می‌کند.
- **ResourceQuota:** تضمین می‌کند یک تیم نتواند تمام منابع را مصرف کند و باعث محرومیت سایر تیم‌ها شود.
- **Context:** به مهندسان اجازه می‌دهد تمرکز خود را روی یک Namespace مشخص قرار دهند تا دستورات را به‌اشتباه در محیط دیگری اجرا نکنند.

### **مثال از شرکت‌های واقعی**

**شرکت‌های SaaS:**

بسیاری از شرکت‌های SaaS به هر مشتری سازمانی یک Namespace اختصاص می‌دهند.

برای مثال:

- مشتری A دارای Namespace با نام `tenant-a` است.
- مشتری B دارای Namespace با نام `tenant-b` است.

برای مشتری A یک ResourceQuota تعریف می‌کنند تا حداکثر بتواند از ۱۰ CPU استفاده کند.

همچنین با استفاده از RBAC دسترسی‌ها را محدود می‌کنند، به‌طوری‌که کاربران مشتری A حتی نتوانند منابع Namespace مشتری B را مشاهده کنند.

با این روش می‌توانند ۱۰۰ مشتری را روی یک کلاستر بزرگ اجرا کنند، بدون اینکه مجبور باشند ۱۰۰ کلاستر مجزا خریداری کنند.

## **۴. مفاهیم اصلی (Core Concepts)**

### **توضیح ساده؛ مثل اینکه بخواهیم برای یک کودک ۱۲ ساله توضیح دهیم**

یک ساختمان اداری بزرگ را تصور کنید:

- ساختمان همان Cluster است.
- هر طبقه یک Namespace است.
- تیم Frontend در طبقه اول قرار دارد.
- تیم Backend در طبقه دوم قرار دارد.
- هر تیم فضای کاری خودش را دارد و میزهای تیم دیگر متعلق به او نیستند. (میزها همان Podها هستند.)

**ResourceQuota** مانند مدیر ساختمان است که به هر طبقه می‌گوید:

«شما فقط اجازه دارید از ۱۰۰ آمپر برق استفاده کنید. اگر بخواهید کامپیوترهای بیشتری به برق وصل کنید و از حد مجاز عبور کنید، فیوز برق قطع می‌شود.»

**Context** مانند کارت ورود شماست. این کارت طوری تنظیم شده که آسانسور را مستقیماً به طبقه موردنظر شما ببرد و لازم نباشد هر روز مقصد را دوباره انتخاب کنید.

### **توضیح در سطح یک مهندس Junior**

Namespace روشی برای گروه‌بندی منابع در Kubernetes است.

برای مثال، می‌توانید دو Pod با نام یکسان `api-server` داشته باشید:

- یکی در Namespace به نام `dev`
- دیگری در Namespace به نام `prod`

این دو با یکدیگر تداخل ندارند.

**ResourceQuota:** سیاستی است که روی یک Namespace اعمال می‌شود و مجموع CPU یا RAM مصرفی آن را محدود می‌کند.

**Context:** تنظیمی در فایل `kubeconfig` است که Namespace پیش‌فرض شما را تغییر می‌دهد؛ بنابراین لازم نیست در تمام دستورات خود `-n dev` را وارد کنید.

### **توضیح فنی (Technical Explanation)**

**Namespace:**

یک شیء اصلی در Kubernetes است. هنگامی که دستور زیر را اجرا می‌کنید:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl get pods
```

</div>











API Server نتایج را بر اساس Namespace موجود در Context فعلی شما فیلتر می‌کند.

**ResourceQuota:**

توسط ResourceQuota Admission Controller اعمال می‌شود.

هنگامی که یک Pod ایجاد می‌شود، API Server درخواست را دریافت و بررسی می‌کند که آیا اضافه‌شدن منابع درخواستی آن باعث عبور از سهمیه Namespace می‌شود یا خیر.

اگر از سهمیه عبور کند، API Server درخواست را با خطای زیر رد می‌کند:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
403 Forbidden
```

</div>











**Context:**

یک مجموعه سه‌تایی از اطلاعات زیر است که در فایل kubeconfig ذخیره می‌شود:

- Cluster
- User
- Namespace

با اجرای دستور زیر، Context فعال تغییر می‌کند:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl config use-context <name>
```

</div>











### **Kubernetes در داخل چگونه این کار را انجام می‌دهد؟**

Namespace در واقع به‌صورت یک رشته در فیلد زیر ذخیره می‌شود:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
metadata:
  namespace: team-alpha
```

</div>











کنترل‌کننده ResourceQuota در پس‌زمینه اجرا می‌شود و به‌صورت مداوم میزان مصرف منابع را با سهمیه‌های تعریف‌شده بررسی می‌کند.

اما اعمال واقعی محدودیت به‌صورت هم‌زمان (Synchronous) در مرحله Admission مربوط به API Server و هنگام ایجاد شیء انجام می‌شود.

### **چرا Kubernetes به این شکل طراحی شده است؟**

Kubernetes برای پشتیبانی از Multi-tenancy طراحی شده است.

- Namespace اجازه می‌دهد چندین تیم یا محیط کاری از یک کلاستر مشترک استفاده کنند.
- ResourceQuota تخصیص منصفانه منابع را تضمین می‌کند.
- Context باعث می‌شود مهندسان به‌راحتی در Namespace صحیح کار کنند و از اجرای تصادفی دستورات در محیط‌های دیگر جلوگیری شود.

## **۵. معماری (Architecture)**

ساختار زیر را در نظر بگیرید:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
[ Cluster ]
   |
   +---> [ Namespace: team-a ] (Quota: 2 CPU)
   |       |
   |       +-> [ Pod 1 (Req: 1 CPU) ]
   |       |
   |       +-> [ Pod 2 (Req: 1 CPU) ]
   |       |
   |       +-> [ Pod 3 (Req: 1 CPU) ]
   |                 |
   |                 +---> API Server:
   |                       "Forbidden! Quota Exceeded!"
   |
   +---> [ Namespace: team-b ] (Quota: 5 CPU)
  |
  +-> [ Pod 1 (Req: 2 CPU) ]
```

</div>











در این مثال، تیم A فقط اجازه مصرف ۲ CPU را دارد. بنابراین Pod سوم به دلیل عبور از سهمیه پذیرفته نمی‌شود.

### **اصطلاحات مهم (Terminology)**

| اصطلاح        | تعریف                                                                          |
| ------------- | ------------------------------------------------------------------------------ |
| Namespace     | یک بخش‌بندی منطقی از کلاستر برای گروه‌بندی و جداسازی منابع                     |
| ResourceQuota | شیئی که مجموع مصرف منابع در یک Namespace را محدود می‌کند                       |
| LimitRange    | شیئی که حداقل، حداکثر و مقادیر پیش‌فرض منابع را برای Podهای منفرد تعیین می‌کند |
| Context       | یک ورودی در kubeconfig که کاربر را به یک کلاستر و Namespace متصل می‌کند        |

### **نحوه عملکرد داخلی (How It Works Internally)**

مراحل زیر را در نظر بگیرید:

1. یک Namespace با نام `team-alpha` ایجاد می‌کنید.
2. یک ResourceQuota در این Namespace تعریف می‌کنید که CPU را به یک هسته محدود می‌کند.
3. دستورات زیر را اجرا می‌کنید:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl create namespace team-alpha
kubectl apply -f quota.yaml
```

</div>











4. یک Pod در Namespace مربوط به `team-alpha` ایجاد می‌کنید که 500m CPU درخواست می‌کند.
5. Admission Controller سهمیه را بررسی می‌کند:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
500m (مصرف موجود) + 500m (مصرف جدید) = 1000m
```

</div>











این مقدار دقیقاً برابر با یک هسته CPU است؛ بنابراین Pod اجازه اجرا می‌گیرد.

6. حالا یک Pod دوم ایجاد می‌کنید که یک CPU کامل درخواست می‌کند.
7. Admission Controller دوباره محاسبه می‌کند:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
500m (مصرف موجود) + 1000m (مصرف جدید) = 1500m
```

</div>











این مقدار از محدودیت 1000m بیشتر است.

در نتیجه، API Server بلافاصله خطای زیر را برمی‌گرداند:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
403 Forbidden: exceeded quota
```

</div>











Pod اصلاً در etcd ذخیره نمی‌شود.

### **گردش کار مرحله‌به‌مرحله (Step-by-Step Workflow)**

1. مدیر سیستم یک Namespace ایجاد می‌کند.
2. مدیر سیستم یک ResourceQuota برای آن Namespace تعریف می‌کند.
3. مدیر سیستم یک Context ایجاد می‌کند که به آن Namespace اشاره دارد.
4. توسعه‌دهنده Context مربوطه را فعال می‌کند.
5. توسعه‌دهنده Podها را Deploy می‌کند.

اگر مصرف منابع از سهمیه تعیین‌شده بیشتر شود، API Server درخواست را رد می‌کند.

### **چرخه عمر (Lifecycle)**

| وضعیت             | توضیح                                                                                                                                                |
| ----------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------- |
| Creation          | Namespace ایجاد می‌شود و تا زمانی که صراحتاً حذف نشود باقی می‌ماند.                                                                                  |
| Deletion          | با حذف Namespace، تمام منابع داخل آن نیز حذف می‌شوند. این کار بسیار خطرناک است.                                                                      |
| Quota Enforcement | محدودیت‌ها به‌صورت مداوم اعمال می‌شوند. اگر سهمیه را کمتر از میزان مصرف فعلی کاهش دهید، Podهای موجود حذف نمی‌شوند؛ اما Pod جدید نمی‌تواند ایجاد شود. |

### **منابعی که دارای Namespace هستند یا نیستند**

| نوع منبع          | دارای Namespace؟ | مثال                             |
| ----------------- | ---------------- | -------------------------------- |
| Pods              | بله              | `kubectl get pods -n default`    |
| Services          | بله              | `kubectl get svc -n kube-system` |
| Deployments       | بله              | `kubectl get deploy -n prod`     |
| Nodes             | خیر              | `kubectl get nodes`              |
| PersistentVolumes | خیر              | `kubectl get pv`                 |
| StorageClasses    | خیر              | `kubectl get sc`                 |

سه مورد آخر در سطح کل کلاستر (Cluster-scoped) قرار دارند.

### **باورهای اشتباه رایج (Common Myths)**

**باور اشتباه اول:**

«Namespace به‌صورت پیش‌فرض جداسازی شبکه ایجاد می‌کند.»

نادرست

Namespace فقط یک گروه‌بندی منطقی است و مرز امنیتی شبکه محسوب نمی‌شود.

به‌صورت پیش‌فرض، Pod در Namespace شماره X می‌تواند Pod در Namespace شماره Y را Ping کند.

برای ایجاد محدودیت شبکه باید از `NetworkPolicy` استفاده کنید.

**باور اشتباه دوم:**

«ResourceQuota میزان CPU مصرفی یک Pod را محدود می‌کند.»

نادرست

ResourceQuota مجموع درخواست منابع (Requests) تمام Podهای یک Namespace را محدود می‌کند.

برای محدودکردن منابع یک Pod به‌صورت جداگانه باید از `resources.limits` استفاده کنید.

## **۶. نمودارهای ASCII**

### **مدل ذهنی**

- Namespace مانند یک اتاق در خانه است.
- ResourceQuota مانند فیوز برق آن اتاق است.
- Context مانند عادتی است که باعث می‌شود همیشه هنگام ورود به خانه ابتدا وارد اتاق نشیمن شوید.







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
[ kubectl config use-context alpha-context ]
   |
   |
   v
   (Sets default namespace to team-alpha)
   |
   v
 [ kubectl get pods ]
   |
   v
 (Queries API Server for team-alpha pods only)
```

</div>











با فعال‌کردن Context، Namespace پیش‌فرض روی `team-alpha` قرار می‌گیرد و دستور `kubectl get pods` فقط Podهای همان Namespace را نمایش می‌دهد.

## **۷. تمرین عملی (Hands-on)**

### **هدف**

در این تمرین می‌خواهیم:

- یک Namespace ایجاد کنیم.
- با ResourceQuota محدودیت منابع ایجاد کنیم.
- یک Context تنظیم کنیم.
- عمداً تلاش کنیم از سهمیه منابع عبور کنیم.

### **مرحله اول: ایجاد Namespace و Context**

ابتدا Namespace را ایجاد کنید:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl create namespace team-alpha
```

</div>











سپس Context را ایجاد کنید:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl config set-context alpha-context \
  --namespace=team-alpha \
  --cluster=kind-$(kind get clusters) \
  --user=kind-$(kind get clusters)
```

</div>











حالا Context را فعال کنید:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl config use-context alpha-context
```

</div>











برای اطمینان از عملکرد صحیح، دستورات زیر را اجرا کنید:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl config current-context
kubectl get pods
```

</div>











خروجی مورد انتظار:

- Context فعلی باید `alpha-context` باشد.
- پیامی مشابه `No resources found in team-alpha namespace` نمایش داده شود.

### **مرحله دوم: اعمال ResourceQuota**

فایلی با نام `quota.yaml` ایجاد کنید:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
apiVersion: v1
kind: ResourceQuota
metadata:
  name: compute-quota
  namespace: team-alpha
spec:
  hard:
 requests.cpu: "1"
 requests.memory: 1Gi
 limits.cpu: "2"
 limits.memory: 2Gi
```

</div>











**توضیح فیلدها:**

- `hard`: محدودیت‌های سخت‌گیرانه منابع برای Namespace.
- `requests.cpu`: مجموع CPU درخواستی تمام Podهای این Namespace نمی‌تواند از یک هسته بیشتر شود.

فایل را اعمال کنید:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl apply -f quota.yaml
```

</div>











### **مرحله سوم: آزمایش Quota (حالت موفق)**

یک Pod ایجاد کنید که نصف CPU را درخواست کند:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl run good-pod \
  --image=nginx:alpine \
  --requests="cpu=500m,memory=256Mi" \
  --limits="cpu=1,memory=512Mi"
```

</div>











برای بررسی وضعیت آن:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl get pods
```

</div>











### **مرحله چهارم: عمداً سیستم را با خطا مواجه کنید**

حالا تلاش کنید یک Pod دوم ایجاد کنید که یک CPU کامل درخواست کند:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl run bad-pod \
  --image=nginx:alpine \
  --requests="cpu=1,memory=256Mi" \
  --limits="cpu=1,memory=512Mi"
```

</div>











**وظایف شما:**

1. هنگام اجرای دستور `bad-pod` چه اتفاقی افتاد؟ آیا بلافاصله خطایی در ترمینال نمایش داده شد یا دستور متوقف ماند؟
2. دستور زیر را اجرا کنید:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl get pods
```

</div>











آیا `bad-pod` در Namespace وجود دارد؟

3\. بر اساس مفاهیم Admission Controller، Kubernetes دقیقاً در چه مرحله‌ای این Pod را رد کرد و چرا؟

**پاسخ تمرین:**

1\. بلافاصله خطا دریافت می‌کنید:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
Error from server (Forbidden):
pods "bad-pod" is forbidden: exceeded quota
```

</div>











2. خیر، Pod با نام `bad-pod` وجود ندارد.
3. درخواست در مرحله Admission Control مربوط به API Server رد شده است.

درخواست هرگز در etcd ذخیره نشده است؛ بنابراین Scheduler و Kubelet نیز هیچ‌گاه از وجود آن مطلع نشده‌اند.

### **مرحله پنجم: پاک‌سازی (Cleanup)**

ابتدا به Context اصلی kind برگردید:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl config use-context kind-$(kind get clusters)
```

</div>











سپس Namespace را حذف کنید:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl delete namespace team-alpha
```

</div>











در نهایت Context ایجادشده را حذف کنید:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl config delete-context alpha-context
```

</div>











## **۸. دستورات مهم (Commands)**







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
# ایجاد Namespace
kubectl create namespace <name>

# ایجاد Context
kubectl config set-context <name> --namespace=<ns> --cluster=<cluster> --user=<user>

# تغییر Context فعال
kubectl config use-context <name>

# نمایش Context فعلی
kubectl config current-context

# نمایش میزان مصرف منابع در مقایسه با محدودیت Namespace
kubectl describe quota -n <ns>

# نمایش تمام Namespaceها
kubectl get ns

# نمایش تمام Contextها
kubectl config get-contexts
```

</div>











## **۹. توضیح YAML**

فایل زیر را بررسی کنید:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
apiVersion: v1
kind: ResourceQuota
metadata:
  name: compute-quota
  namespace: team-alpha
spec:
  hard:
 requests.cpu: "1"
 requests.memory: 1Gi
 limits.cpu: "2"
 limits.memory: 2Gi
```

</div>











### **توضیح فیلد به فیلد**

| فیلد                 | توضیح                                         |
| -------------------- | --------------------------------------------- |
| `metadata.namespace` | Namespaceای که این Quota روی آن اعمال می‌شود. |
| `spec.hard`          | محدودیت‌های سخت‌گیرانه منابع برای Namespace.  |
| `requests.cpu`       | حداکثر مجموع CPU درخواستی تمام Podها.         |
| `requests.memory`    | حداکثر مجموع حافظه درخواستی تمام Podها.       |
| `limits.cpu`         | حداکثر مجموع CPU Limit تمام Podها.            |
| `limits.memory`      | حداکثر مجموع Memory Limit تمام Podها.         |

## **۱۰. نکات محیط Production**

**۱. هرگز از Namespace پیش‌فرض استفاده نکنید.**

همیشه برای برنامه‌ها و تیم‌ها Namespaceهای اختصاصی ایجاد کنید.

**۲. همیشه از ResourceQuota استفاده کنید.**

در یک کلاستر چندمستاجری، هیچ Namespaceای را بدون ResourceQuota رها نکنید.

یک Pod که منابع زیادی مصرف می‌کند، ممکن است باعث اختلال در کل کلاستر شود.

**۳. از LimitRange استفاده کنید.**

اگر یک Namespace دارای ResourceQuota باشد، Podها باید CPU و Memory Requests را مشخص کنند.

با استفاده از LimitRange می‌توانید مقادیر پیش‌فرض Requests را به‌صورت خودکار تنظیم کنید تا توسعه‌دهندگان مجبور نباشند در تک‌تک Podها این مقادیر را مشخص کنند.

**۴. از Namespace محافظت کنید.**

با استفاده از RBAC دسترسی توسعه‌دهندگان برای حذف Namespaceها را محدود کنید.

## **۱۱. چه زمانی از Namespace استفاده کنیم و چه زمانی نکنیم؟**

### **موارد استفاده**

از Namespace در شرایط زیر استفاده کنید:

- جداسازی محیط‌های Dev، Staging و Prod در یک کلاستر.
- جداسازی تیم‌ها مانند Frontend، Backend و Data.
- اعمال ResourceQuota و سیاست‌های RBAC متفاوت برای گروه‌های مختلف.

### **مواردی که بهتر است از Namespace استفاده نکنیم**

- اگر مشتریان مختلف به جداسازی فیزیکی و امنیتی بسیار سخت‌گیرانه نیاز دارند، از کلاسترهای جداگانه استفاده کنید.
- اگر برنامه‌هایی دارید که باید بدون پیچیدگی‌های مربوط به NetworkPolicy با یکدیگر ارتباط برقرار کنند، استفاده از Namespaceهای متعدد ممکن است پیچیدگی بیشتری ایجاد کند.

## **۱۲. ملاحظات عملکرد و امنیت (Performance and Security)**

### **عملکرد (Performance)**

Namespaceها تأثیر بسیار ناچیزی بر عملکرد دارند.

آن‌ها در واقع به‌عنوان پیشوندهای رشته‌ای در etcd عمل می‌کنند.

بااین‌حال، وجود بیش از ۵۰۰۰ Namespace ممکن است در صورت انجام عملیات List بدون فیلتر مناسب، کمی باعث کندشدن API Server شود.

### **امنیت (Security)**

Namespaceها یکی از مرزهای اصلی کنترل دسترسی RBAC هستند.

می‌توانید دسترسی یک کاربر را طوری محدود کنید که فقط منابع Namespace خودش را مشاهده کند.

اما توجه داشته باشید که Namespace به‌صورت پیش‌فرض یک مرز امنیتی شبکه نیست.

## **۱۳. بهترین روش‌ها (Best Practices)**

- همیشه Namespaceهای اختصاصی ایجاد کنید.
- همیشه از ResourceQuota استفاده کنید.
- برای تعیین Requests پیش‌فرض از LimitRange استفاده کنید.
- با RBAC از Namespaceها محافظت کنید.
- برای جابه‌جایی بین Namespaceها از Context استفاده کنید.
- هرگز Namespace مربوط به Production را به‌صورت تصادفی حذف نکنید.

## **۱۴. اشتباهات رایج (Common Mistakes)**

| اشتباه                          | دلیل وقوع                       | راه جلوگیری                                             |
| ------------------------------- | ------------------------------- | ------------------------------------------------------- |
| `kubectl delete namespace prod` | حذف تصادفی محیط Production      | قبل از اجرای دستورات مخرب، Context را بررسی کنید.       |
| فراموش‌کردن `-n`                | قرارنداشتن در Namespace صحیح    | برای تعیین Namespace پیش‌فرض از Context استفاده کنید.   |
| تصور جداسازی شبکه               | Namespace شبکه را جدا نمی‌کند.  | برای جداسازی شبکه از NetworkPolicy استفاده کنید.        |
| استفاده‌نکردن از ResourceQuota  | مصرف بیش‌ازحد منابع توسط یک تیم | همیشه در کلاسترهای چندمستاجری ResourceQuota تعریف کنید. |

## **۱۵. عیب‌یابی (Troubleshooting)**

### **مشکل اول: خطای Exceeded Quota**

**نشانه:**







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
Error from server (Forbidden): exceeded quota
```

</div>











**علت:**

مقدار منابع درخواستی Pod از سهمیه Namespace بیشتر است.

برای بررسی وضعیت:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl describe quota -n <namespace>
```

</div>











**راه‌حل:**

- سهمیه Namespace را افزایش دهید.
- یا مقدار Requests مربوط به Deployment جدید را کاهش دهید.

### **مشکل دوم: Pod در خروجی kubectl get pods نمایش داده نمی‌شود**

**علت احتمالی:**

Context یا Namespace اشتباه انتخاب شده است.

برای بررسی:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl config current-context
kubectl get pods -n <namespace>
```

</div>











**راه‌حل:**

با دستور زیر به Context صحیح تغییر وضعیت دهید:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl config use-context <name>
```

</div>











### **مشکل سوم: حذف Namespace متوقف می‌شود**

**علت:**

هنوز منابعی در Namespace وجود دارند.

برای بررسی:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl get all -n <namespace>
```

</div>











**راه‌حل:**

ابتدا منابع موجود در Namespace را حذف کنید و سپس Namespace را حذف کنید.

## **۱۶. سؤالات مصاحبه (Interview Questions)**

### **سؤال ۱: Namespace در Kubernetes چیست؟**

**پاسخ:**

Namespace یک بخش‌بندی منطقی در داخل کلاستر Kubernetes است که برای گروه‌بندی و جداسازی منابع استفاده می‌شود.

این قابلیت به چندین تیم یا محیط کاری اجازه می‌دهد از یک کلاستر مشترک استفاده کنند، بدون اینکه در مدیریت منابع یکدیگر تداخل داشته باشند.

### **سؤال ۲: سه منبع Kubernetes را نام ببرید که دارای Namespace نیستند.**

**پاسخ:**

- Nodes
- PersistentVolumes
- StorageClasses

این منابع در سطح کل کلاستر (Cluster-scoped) قرار دارند.

### **سؤال ۳: Kubernetes در چه مرحله‌ای ResourceQuota را اعمال می‌کند؟**

**پاسخ:**

در مرحله Admission Control مربوط به API Server.

درخواست قبل از ذخیره‌شدن در etcd رد می‌شود. این کار تضمین می‌کند وضعیت کلاستر از محدودیت‌های تعیین‌شده عبور نکند.

### **سؤال ۴: اگر در Namespaceای که ResourceQuota دارد، یک Pod ایجاد کنید اما Resources.Requests را مشخص نکنید، چه اتفاقی می‌افتد؟**

**پاسخ:**

API Server درخواست را رد می‌کند.

اگر Quota فعال باشد، تمام Podهای آن Namespace باید Requests را به‌صورت صریح مشخص کنند تا Quota Controller بتواند مجموع مصرف منابع را محاسبه کند.

### **سؤال ۵: می‌خواهید به یک توسعه‌دهنده دسترسی به کلاستر بدهید، اما فقط اجازه مشاهده Namespace مربوط به Dev را داشته باشد. چگونه این کار را انجام می‌دهید؟**

**پاسخ:**

از ترکیب Namespace، Context و RBAC استفاده می‌کنم.

مراحل:

1. یک Namespace با نام `dev` ایجاد می‌کنم.
2. یک Role تعریف می‌کنم که فقط در محدوده Namespace مربوط به Dev اجازه عملیات `get`، `list` و `create` روی منابع را داشته باشد.
3. با استفاده از RoleBinding، این Role را به حساب کاربری توسعه‌دهنده متصل می‌کنم.
4. در نهایت یک فایل kubeconfig در اختیار او قرار می‌دهم که Context پیش‌فرض آن به Namespace مربوط به Dev اشاره می‌کند.

### **سؤال ۶: آیا Namespaceها به‌صورت پیش‌فرض جداسازی شبکه ایجاد می‌کنند؟**

**پاسخ:**

خیر.

برای جداسازی شبکه باید از NetworkPolicy استفاده کنید.

### **سؤال ۷: آیا حذف یک Namespace باعث حذف تمام منابع داخل آن می‌شود؟**

**پاسخ:**

بله.

با حذف Namespace، منابع متعلق به آن نیز حذف می‌شوند.

## **۱۷. سؤالات سناریومحور (Scenario Questions)**

### **سناریو ۱: جداسازی محیط‌های Dev، Staging و Prod**

شما باید محیط‌های Dev، Staging و Prod را در یک کلاستر از یکدیگر جدا کنید. چگونه این ساختار را طراحی می‌کنید؟

**پاسخ:**

سه Namespace ایجاد می‌کنم:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
dev
staging
prod
```

</div>











سپس:

- برای هر Namespace یک ResourceQuota تعریف می‌کنم.
- برای هر Namespace یک Context ایجاد می‌کنم.
- با استفاده از RBAC دسترسی‌ها را محدود می‌کنم.

برای مثال، توسعه‌دهندگان فقط به Dev دسترسی دارند، اما تیم SRE می‌تواند به تمام محیط‌ها دسترسی داشته باشد.

### **سناریو ۲: ردشدن Pod به دلیل Exceeded Quota**

یک توسعه‌دهنده گزارش می‌دهد که Pod او با خطای زیر رد می‌شود:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
exceeded quota
```

</div>











چگونه مشکل را بررسی می‌کنید؟

**پاسخ:**

ابتدا دستور زیر را اجرا می‌کنم:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl describe quota -n <namespace>
```

</div>











ستون‌های `Used` و `Hard` را بررسی می‌کنم.

سپس بررسی می‌کنم آیا CPU مصرف‌شده به محدودیت تعیین‌شده رسیده است یا خیر.

در مرحله بعد، Resource Requests مربوط به Pod را بررسی می‌کنم.

### **سناریو ۳: پروژه کوچک با LimitRange**

یک Namespace با نام `limits-test` ایجاد کنید.

یک LimitRange تعریف کنید که برای هر Pod، در صورت مشخص‌نکردن منابع، مقادیر پیش‌فرض زیر را تنظیم کند:

- CPU Request برابر با `100m`
- CPU Limit برابر با `500m`

سپس یک Pod از نوع Nginx بدون مشخص‌کردن منابع Deploy کنید.

در پایان دستور زیر را اجرا کنید:







<div dir="ltr" style="text-align: left; font-family: 'B Nazanin', Tahoma, sans-serif;">

```
kubectl describe pod <name>
```

</div>











بررسی کنید که آیا Kubernetes مقادیر پیش‌فرض CPU Request و CPU Limit را به‌صورت خودکار به Pod اضافه کرده است یا خیر.

## **۱۸. آزمون (Quiz)**

**سؤال ۱: Namespace چیست؟**

A. یک کلاستر فیزیکی

B. یک بخش‌بندی منطقی در داخل کلاستر

C. نوعی Pod

D. یک NetworkPolicy

**سؤال ۲: ResourceQuota چه چیزی را محدود می‌کند؟**

A. مصرف CPU یک Pod به‌صورت مجزا

B. مجموع مصرف منابع در یک Namespace

C. ترافیک شبکه

D. مصرف فضای ذخیره‌سازی

**سؤال ۳: Context چیست؟**

A. پیکربندی یک Pod

B. یک ورودی در kubeconfig که کاربر، کلاستر و Namespace را به یکدیگر متصل می‌کند.

C. یک NetworkPolicy

D. یک Service

**سؤال ۴: ResourceQuota در چه مرحله‌ای اعمال می‌شود؟**

A. در Scheduler

B. در مرحله Admission Control مربوط به API Server

C. در Kubelet

D. در Controller Manager

**سؤال ۵: کدام منبع دارای Namespace نیست؟**

A. Pods

B. Services

C. Nodes

D. Deployments

**پاسخ‌ها:**

| سؤال | پاسخ صحیح |
| ---- | --------- |
| ۱    | B         |
| ۲    | B         |
| ۳    | B         |
| ۴    | B         |
| ۵    | C         |

## **۱۹. مرور درس (Revision)**

### **مرور یک‌دقیقه‌ای**

- **Namespace:** گروه‌بندی منطقی منابع.
- **Context:** تغییر Namespace پیش‌فرض.
- **ResourceQuota:** محدودیت مجموع منابع.
- **Exceeded Quota:** خطای 403 Forbidden در مرحله Admission.

### **ترفندهای به‌خاطرسپاری (Memory Trick)**

- Namespace: یک طبقه در ساختمان اداری.
- ResourceQuota: فیوز برق آن طبقه؛ اگر وسایل برقی بیش‌ازحد وصل کنید، فیوز قطع می‌شود.
- Context: کارت ورود شما که به‌صورت خودکار آسانسور را به طبقه موردنظر می‌برد.

### **نکات کلیدی**

| مفهوم                | نکته                |
| -------------------- | ------------------- |
| Namespace            | جداسازی منطقی       |
| ResourceQuota        | محدودیت مجموع منابع |
| Context              | تغییر Namespace     |
| Admission Controller | مسئول اعمال محدودیت |
| 403 Forbidden        | عبور از سهمیه مجاز  |

## **۲۰. برگه تقلب (Cheat Sheet)**

| دستور                                                    | کاربرد                                          |
| -------------------------------------------------------- | ----------------------------------------------- |
| `kubectl create namespace <name>`                        | ایجاد Namespace                                 |
| `kubectl config set-context <name> --namespace=<ns> ...` | ایجاد Context                                   |
| `kubectl config use-context <name>`                      | تغییر Context فعال                              |
| `kubectl describe quota -n <ns>`                         | نمایش مصرف منابع در مقایسه با محدودیت Namespace |
| `kubectl get ns`                                         | نمایش تمام Namespaceها                          |

## **۲۱. منابع (References)**

- مستندات Kubernetes: Namespaces
- مستندات Kubernetes: Resource Quotas
- مستندات Kubernetes: LimitRange
- مستندات Kubernetes: Configure Access to Multiple Clusters

## **۲۲. نمودارهای مستقل (Standalone Diagrams)**

برای مشاهده نمودارهای ASCII بزرگ‌تر و قابل استفاده مجدد، به فایل زیر مراجعه کنید:

`01-fundamentals-container-anatomy.txt`

عنوان: ساختار داخلی Container و مفاهیم پایه آن.

## **۲۳. درس‌های مرتبط (Related Lessons)**

- **درس ۱:** ساختار داخلی Container؛ شامل Container، Namespaceها و cgroups.
- **درس ۱۱:** RBAC و Service Accounts؛ امنیت API Server.
- **درس ۱۳:** Network Policies؛ جداسازی شبکه.

## **۲۴. درس بعدی (Coming Next)**

حالا که با Namespaceها و Contextها آشنا شدید، در درس بعدی با مفاهیم اصلی و اصطلاحات پایه Kubernetes بیشتر آشنا خواهید شد.

**پایان درس ۲۳**



</div>

<!-- mdindex-back-start -->
[⬅ بازگشت به فهرست](index.md)
<!-- mdindex-back-end -->
