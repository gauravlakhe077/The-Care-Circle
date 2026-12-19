"use client"

import { useState } from "react"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs"
import { AskVerify } from "@/components/ask-verify"
import { ActionCenter } from "@/components/action-center"
import { ReviewerQueue } from "@/components/reviewer-queue"
import { DocumentLibrary } from "@/components/document-library"
import { AuditTrail } from "@/components/audit-trail"
import { EvaluationDashboard } from "@/components/evaluation-dashboard"
import { Shield, FileText, Gavel, FileSearch, Activity, BarChart3 } from "lucide-react"

export default function Home() {
  const [activeTab, setActiveTab] = useState("verify")

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <header className="border-b bg-white">
        <div className="container mx-auto px-4 py-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center space-x-3">
              <div className="p-2 bg-primary/10 rounded-lg">
                <Shield className="h-6 w-6 text-primary" />
              </div>
              <div>
                <h1 className="text-2xl font-bold text-gray-900">TruthEngine</h1>
                <p className="text-sm text-gray-600">Preventing unsupported claims from driving actions</p>
              </div>
            </div>
            <div className="flex items-center space-x-2 text-sm">
              <div className="px-3 py-1 bg-green-100 text-green-700 rounded-full font-medium">
                System Online
              </div>
              <div className="px-3 py-1 bg-blue-100 text-blue-700 rounded-full font-medium">
                Deterministic Mode
              </div>
            </div>
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main className="container mx-auto px-4 py-8">
        <Tabs value={activeTab} onValueChange={setActiveTab} className="space-y-6">
          <TabsList className="bg-white p-1 shadow-sm">
            <TabsTrigger value="verify" className="data-[state=active]:bg-primary data-[state=active]:text-white">
              <Shield className="h-4 w-4 mr-2" />
              Ask & Verify
            </TabsTrigger>
            <TabsTrigger value="actions">
              <Gavel className="h-4 w-4 mr-2" />
              Action Center
            </TabsTrigger>
            <TabsTrigger value="reviews">
              <FileSearch className="h-4 w-4 mr-2" />
              Reviewer Queue
            </TabsTrigger>
            <TabsTrigger value="documents">
              <FileText className="h-4 w-4 mr-2" />
              Document Library
            </TabsTrigger>
            <TabsTrigger value="audit">
              <Activity className="h-4 w-4 mr-2" />
              Audit Trail
            </TabsTrigger>
            <TabsTrigger value="evaluation">
              <BarChart3 className="h-4 w-4 mr-2" />
              Evaluation
            </TabsTrigger>
          </TabsList>

          <TabsContent value="verify" className="space-y-6">
            <AskVerify />
          </TabsContent>

          <TabsContent value="actions">
            <ActionCenter />
          </TabsContent>

          <TabsContent value="reviews">
            <ReviewerQueue />
          </TabsContent>

          <TabsContent value="documents">
            <DocumentLibrary />
          </TabsContent>

          <TabsContent value="audit">
            <AuditTrail />
          </TabsContent>

          <TabsContent value="evaluation">
            <EvaluationDashboard />
          </TabsContent>
        </Tabs>
      </main>

      {/* Footer */}
      <footer className="border-t bg-white mt-12">
        <div className="container mx-auto px-4 py-6">
          <div className="text-center text-sm text-gray-600">
            <p>TruthEngine v1.0.0 • Evidence-based verification and action gating</p>
            <p className="mt-1">Server: <span className="font-mono">{process.env.NEXT_PUBLIC_API_URL || "http://localhost:8000"}</span></p>
          </div>
        </div>
      </footer>
    </div>
  )
}
