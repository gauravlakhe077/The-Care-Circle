"use client"

import { useEffect, useState } from "react"
import { apiRequest } from "@/lib/api"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"

type EvaluationRun = { id: number; run_name: string; started_at: string; completed_at: string | null; summary: Record<string, number> | null }
const labels: Record<string, string> = { overall_accuracy: "Overall accuracy", unsupported_catch_rate: "Unsupported claim catch rate", false_hold_rate: "False hold rate", citation_faithfulness: "Citation faithfulness", conflict_resolution_accuracy: "Conflict resolution", partial_progress_rate: "Partial progress" }

export function EvaluationDashboard() {
  const [runs, setRuns] = useState<EvaluationRun[]>([]); const [message, setMessage] = useState(""); const [busy, setBusy] = useState(false)
  const refresh = async () => setRuns(await apiRequest<EvaluationRun[]>("/api/evaluation/runs"))
  useEffect(() => { refresh().catch((error) => setMessage(error.message)) }, [])
  async function runEvaluation() {
    setBusy(true); setMessage("")
    try { await apiRequest("/api/evaluation/run", { method: "POST" }); setMessage("Evaluation completed."); await refresh() }
    catch (error) { setMessage(error instanceof Error ? error.message : "Evaluation failed.") }
    finally { setBusy(false) }
  }
  return <div className="space-y-6"><Card><CardHeader><CardTitle>Evaluation Dashboard</CardTitle><CardDescription>Run the saved evaluation cases and review metrics returned by the backend.</CardDescription></CardHeader><CardContent><Button onClick={runEvaluation} disabled={busy}>{busy ? "Running cases…" : "Run evaluation"}</Button>{message && <p role="status" className="mt-3 text-sm">{message}</p>}</CardContent></Card>
    <Card><CardHeader><CardTitle>Recent runs</CardTitle></CardHeader><CardContent className="space-y-4">{!runs.length && <p className="text-sm text-gray-600">No evaluation runs yet.</p>}
      {runs.map((run) => <section key={run.id} className="rounded-md border p-4"><div className="flex flex-wrap justify-between gap-2"><strong>{run.run_name || `Run #${run.id}`}</strong><span className="text-sm text-gray-600">{new Date(run.started_at).toLocaleString()}</span></div>
        {run.summary && <div className="mt-3 grid gap-2 sm:grid-cols-2 lg:grid-cols-3">{Object.entries(run.summary).map(([key, value]) => <div key={key} className="rounded bg-gray-50 p-3"><div className="text-xs text-gray-600">{labels[key] || key.replaceAll("_", " ")}</div><div className="text-lg font-semibold">{key === "total_cases" ? value : `${(value * 100).toFixed(1)}%`}</div></div>)}</div>}
      </section>)}
    </CardContent></Card></div>
}
