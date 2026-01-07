def fetchAndSaveVertexIds(g, typeNames, filePath) {
    int step = 100

    new File(filePath).withWriter { writer ->
        typeNames.each { typeName ->
            int start = 0
            int totalFetched = 0
            long inEdgeTotal = 0

            writer.writeLine("\n=== Fetching data for __typeName: '${typeName}' ===")
            println '\nFetching data for __typeName: ' + typeName

            while (true) {
                println "Fetching vertices with range ${start} to ${start + step}"

                def results = g.V().has('__typeName', typeName)
                                   .order().by(id())
                                   .range(start, start + step)
                                   .project('id', 'inECount')
                                     .by(id())
                                     .by(inE().count())
                                   .toList()

                if (results.isEmpty()) {
                    println "No more vertices for '${typeName}'"
                    break
                }

                totalFetched += results.size()

                results.each { row ->
                    writer.writeLine("vertexId=${row.id}, inECount=${row.inECount}")
                    inEdgeTotal += row.inECount
                }

                start += step
            }

            writer.writeLine("TOTAL inE().count for __typeName '${typeName}' = ${inEdgeTotal}")
            writer.writeLine("Total vertices fetched = ${totalFetched}")
            writer.writeLine('=====================================================')

            println "✅ Saved ${totalFetched} vertices for '${typeName}'"
        }
    }
}

if (binding.variables.containsKey('g')) {
    long startTime = System.currentTimeMillis()
    println 'Start Time: ' + new Date(startTime).toString()

    def typeNames = [
        'qADjUJMmT1LKxGzEHY2w8q',
        'OaPklyvb6UpX5V3fbzWt9T',
        'a0NlWc5Z1x3U76xGtNi9fK',
        'FWJ9wNRRhwoLsVPeOje0hT',
        'My6w4dRE8GEwlLFwhD9MeN',
        'DniuwX9V9550LBZFhlg8tk',
        'ai7ffxXx3Tcrxva3NIcGER',
        'EuZfV5vXc1J5qjT9izoBbr',
        'lvQxTeVHZoChLzAhLXPlVR',
        'aWFHXhDrZhatcpdnVRWLXH',
        'VYdi8IRXNJN3SMqXzRvRV8',
        'COh6nI7nYuvRV8RjObTs2o',
        'w4XAIXU7gLh3gCHAZVeKWP',
        'jrViwL8s8cHr2z5TbJlecg',
        'YnMA0W5a9NLd4vCElrHWmO',
        'dOFE3UzqOrVVerNtC4lExq'
    ]

    def filePath = './vertex_ids.txt'
    fetchAndSaveVertexIds(g, typeNames, filePath)

    long endTime = System.currentTimeMillis()
    println '\nEnd Time: ' + new Date(endTime).toString()
    println 'Elapsed Time: ' + (endTime - startTime) + ' ms'
    println "All output written to: ${filePath}"
} else {
    println "Graph traversal source 'g' is not defined."
}
