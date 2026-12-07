<?xml version="1.0" encoding="UTF-8"?>

<xsl:stylesheet version="1.0"
                xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
                xmlns:s="http://westbound.example/story"
                xmlns:l="http://westbound.example/locations"
                exclude-result-prefixes="s l">

    <xsl:output method="html" encoding="UTF-8" indent="yes"/>

    <!-- Main template -->
    <xsl:template match="/">
        <html>
            <head>
                <title>Westbound Trail Guide</title>
            </head>

            <body>
                <h1>Westbound Trail Guide</h1>

                <!-- Count all ending scenes -->
                <p>
                    Total possible endings:
                    <xsl:value-of select="count(/s:story/s:scene[@ending='true'])"/>
                </p>

                <h2>Locations</h2>

                <ul>
                    <xsl:for-each select="document('locations.xml')/l:locations/l:location">
                        <xsl:sort select="l:name" order="ascending"/>

                        <li>
                            <h3>
                                <xsl:value-of select="l:name"/>
                            </h3>

                            <p>
                                <xsl:value-of select="l:description"/>
                            </p>
                        </li>
                    </xsl:for-each>
                </ul>

                <h2>All Scenes</h2>

                <ul>
                    <xsl:apply-templates
                            select="s:story/s:scene"
                            mode="all-scenes">
                        <xsl:sort select="s:title" order="ascending"/>
                    </xsl:apply-templates>
                </ul>

                <h2>Ending Scenes</h2>

                <ul>
                    <xsl:apply-templates
                            select="s:story/s:scene[@ending='true']"
                            mode="endings-only">
                        <xsl:sort select="s:title" order="ascending"/>
                    </xsl:apply-templates>
                </ul>

            </body>
        </html>
    </xsl:template>

    <!-- Mode 1: Display every scene -->
    <xsl:template match="s:scene" mode="all-scenes">

        <!-- Get the location ID from the current scene -->
        <xsl:variable name="locationId" select="@locationId"/>

        <!-- Look up that location in locations.xml -->
        <xsl:variable name="location"
                      select="document('locations.xml')/l:locations/l:location[@id = $locationId]"/>

        <li>
            <h3>
                <xsl:value-of select="s:title"/>
            </h3>

            <p>
                Location:
                <xsl:value-of select="$location/l:name"/>
            </p>

            <p>
                <xsl:value-of select="s:description"/>
            </p>
        </li>

    </xsl:template>

    <!-- Mode 2: Display ending scenes only -->
    <xsl:template match="s:scene" mode="endings-only">

        <li>
            <strong>
                <xsl:value-of select="s:title"/>
            </strong>

            <p>
                <xsl:value-of select="s:description"/>
            </p>
        </li>

    </xsl:template>

</xsl:stylesheet>
