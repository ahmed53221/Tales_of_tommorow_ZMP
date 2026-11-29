not function viewPartyCongress() {
    if (!st) {
      return '<h2 class="scene-title"> Party Congress</h2><p class="lead">Start a game to manage your party.</p>';
    }
    
    var congress = st.congress;
    if (!congress) {
      initPartyCongress(st);
      congress = st.congress;
    }
    
    var html = '';
    html += '<h2 class="scene-title"> ZMP Party Congress</h2>';
    html += '<p class="lead">Manage your party\'s policies and internal factions.</p>';
    
    html += '<div class="result-box" style="border:2px solid #ffd700;margin-bottom:15px;">';
    html += '<div style="display:flex;justify-content:space-between;align-items:center;">';
    html += '<span style="font-size:1.2rem;"> Congress Points</span>';
    html += '<span style="font-size:2rem;color:#ffd700;font-weight:bold;">' + congress.points + '</span>';
    html += '</div>';
    html += '<div style="font-size:0.8rem;color:#888;">Earn points through party actions and congress resolutions</div>';
    if (congress.nextCongressWeek) {
      html += '<div style="font-size:0.8rem;color:#888;margin-top:4px;">Next Congress Session: Week ' + congress.nextCongressWeek + '</div>';
    }
    html += '</div>';
    
    if (congress.activeResolution) {
      var res = congress.activeResolution;
      html += '<div class="result-box" style="border:2px solid #ff6b6b;margin-bottom:15px;">';
      html += '<h3 style="color:#ff6b6b;"> CONGRESS IN SESSION</h3>';
      html += '<p>' + esc(res.desc) + '</p>';
      html += '<div style="display:flex;flex-direction:column;gap:8px;margin-top:10px;">';
      res.options.forEach(function(opt, i) {
        html += '<button class="act" onclick="UI.resolveCongress(' + i + ')" style="text-align:left;">';
        html += '<b>' + esc(opt.text) + '</b>';
        html += '<span class="d" style="color:#ffcc00;">' + esc(opt.desc) + '</span>';
        html += '</button>';
      });
      html += '</div>';
      html += '</div>';
    } else if (st.week >= (congress.nextCongressWeek || 13)) {
      html += '<div class="btn-row" style="margin:10px 0;">';
      html += '<button class="btn" onclick="UI.callCongress()"> Call a Party Congress</button>';
      html += '</div>';
    }
    
    html += '<h3>📋 Party Policies</h3>';
    html += '<div style="display:grid;grid-template-columns:1fr 1fr;gap:8px;">';
    var policyNames = {
      education: ' Education',
      economy: ' Economy',
      healthcare: '🏥 Healthcare',
      infrastructure: '🏗️ Infrastructure',
      justice: '⚖️ Justice',
      technology: '💻 Technology',
      arts: ' Arts',
      sports: '🏅 Sports'
    };
    for (var pid in congress.policies) {
      var p = congress.policies[pid];
      var canUpgrade = congress.points >= p.cost && p.level < p.max;
      var name = policyNames[pid] || pid;
      html += '<div style="background:rgba(255,255,255,0.03);border-radius:4px;padding:8px 12px;border-left:3px solid ' + (p.level >= p.max ? '#5fae3c' : '#666') + ';">';
      html += '<div style="display:flex;justify-content:space-between;align-items:center;">';
      html += '<span style="font-weight:bold;">' + name + '</span>';
      html += '<span>Level ' + p.level + '/' + p.max + '</span>';
      html += '</div>';
      html += '<div class="meter" style="height:4px;margin:4px 0;"><i style="width:' + ((p.level / p.max) * 100) + '%;background:' + (p.level >= p.max ? '#5fae3c' : '#ffd700') + ';"></i></div>';
      html += '<div style="display:flex;justify-content:space-between;font-size:0.75rem;color:#888;">';
      html += '<span>Cost: ' + p.cost + ' points</span>';
      if (p.level < p.max) {
        html += '<button class="chip" ' + (canUpgrade ? '' : 'disabled style="opacity:0.5;"') + ' onclick="UI.upgradePolicy(\'' + pid + '\')">';
        html += 'Upgrade';
        html += '</button>';
      } else {
        html += '<span style="color:#5fae3c;"> MAX</span>';
      }
      html += '</div>';
      html += '</div>';
    }
    html += '</div>';
    
    html += '<h3 style="margin-top:15px;">⚖️ Faction Influence</h3>';
    html += '<div style="display:grid;grid-template-columns:1fr 1fr;gap:4px;">';
    var factionNames = {
      loyalists: ' Loyalists',
      gamers: '🎮 Gamers',
      girls: '👩 Girls',
      spirit: '✨ Spirit'
    };
    var totalInfluence = 0;
    for (var fid in congress.factionInfluence) {
      totalInfluence += congress.factionInfluence[fid];
    }
    for (var fid in congress.factionInfluence) {
      var inf = congress.factionInfluence[fid];
      var pct = totalInfluence > 0 ? Math.round((inf / totalInfluence) * 100) : 25;
      var isActive = fid === congress.currentFaction;
      html += '<div style="background:rgba(255,255,255,0.03);border-radius:4px;padding:6px 10px;' + (isActive ? 'border:1px solid #ffd700;' : '') + '">';
      html += '<div style="display:flex;justify-content:space-between;">';
      html += '<span>' + (factionNames[fid] || fid) + '</span>';
      html += '<span>' + pct + '%</span>';
      html += '</div>';
      html += '<div class="meter" style="height:3px;"><i style="width:' + pct + '%;background:' + (isActive ? '#ffd700' : '#666') + ';"></i></div>';
      html += '</div>';
    }
    html += '</div>';
    
    if (congress.congressHistory && congress.congressHistory.length > 0) {
      html += '<h3 style="margin-top:15px;">📜 Congress History</h3>';
      html += '<div style="max-height:120px;overflow-y:auto;font-size:0.8rem;">';
      var history = congress.congressHistory.slice(-10).reverse();
      history.forEach(function(h) {
        html += '<div style="display:flex;justify-content:space-between;padding:2px 0;border-bottom:1px solid #222;">';
        html += '<span>Week ' + h.week + ': ' + h.reason + '</span>';
        html += '<span style="color:#ffd700;">+' + h.points + '⭐</span>';
        html += '</div>';
      });
      html += '</div>';
    }
    
    return html;
  }

  function viewPartyAmbitions() {
    if (!st) {
      return '<h2 class="scene-title"> Party Ambitions</h2><p class="lead">Start a game to see parties compete.</p>';
    }
    
    initPartyAmbitions(st);
    var system = st.partyAmbitions;
    
    var html = '';
    html += '<h2 class="scene-title"> Party Ambitions</h2>';
    html += '<p class="lead">Other parties are competing for power. Watch their ambitions!</p>';
    
    html += '<div class="result-box" style="margin-bottom:15px;">';
    html += '<h3> Competition Level</h3>';
    html += '<div style="display:flex;justify-content:space-between;align-items:center;">';
    html += '<span>ZMP vs Other Parties:</span>';
    var comp = system.partyCompetition || 0;
    var compLabel = comp < 30 ? '🟢 Low' : comp < 60 ? '🟡 Medium' : ' High';
    html += '<span style="font-size:1.2rem;font-weight:bold;color:' + (comp < 30 ? '#5fae3c' : comp < 60 ? '#ffcc00' : '#ff0000') + ';">' + compLabel + ' (' + comp + '%)</span>';
    html += '</div>';
    html += '<div class="meter" style="height:6px;margin:4px 0;"><i style="width:' + Math.min(100, comp) + '%;background:' + (comp < 30 ? '#5fae3c' : comp < 60 ? '#ffcc00' : '#ff0000') + ';"></i></div>';
    if (system.dominantParty) {
      var p = E.getParty(system.dominantParty);
      html += '<div style="font-size:0.85rem;color:#ffcc00;">⚡ Dominant Party: ' + (p ? p.short : system.dominantParty) + '</div>';
    }
    html += '</div>';
    
    html += '<h3>📋 Party Ambitions</h3>';
    var parties = activeParties(st);
    var hasActive = false;
    
    parties.forEach(function(p) {
      if (p.id === 'ZMP' || p.id === 'other') return;
      
      var data = system.activeParties[p.id];
      if (!data) return;
      
      hasActive = true;
      var support = E.getPartySupport(st, p.id);
      var color = p.id === 'zpf' ? '#006400' : p.color;
      
      html += '<div class="result-box" style="border-left:4px solid ' + color + ';margin:6px 0;padding:8px 12px;">';
      html += '<div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;">';
      html += '<span style="color:' + color + ';font-weight:bold;">' + esc(p.short) + '</span>';
      html += '<span style="font-size:0.8rem;color:#888;">Strength: ' + data.strength + '/10 | Support: ' + Math.round(support) + '%</span>';
      html += '</div>';
      
      var ambition = data.ambition;
      html += '<div style="font-size:0.9rem;margin:4px 0;">';
      html += '<span style="color:#ffcc00;">🎯 ' + esc(ambition.name) + '</span>';
      html += ' <span style="color:#888;">- ' + esc(ambition.desc) + '</span>';
      html += '</div>';
      
      var progress = data.completed ? 100 : Math.min(100, (data.progress || 0));
      html += '<div class="meter" style="height:4px;margin:4px 0;"><i style="width:' + progress + '%;background:' + (data.completed ? '#5fae3c' : '#ffcc00') + ';"></i></div>';
      
      if (data.completed) {
        html += '<div style="font-size:0.75rem;color:#5fae3c;"> Completed Week ' + data.completionWeek + '</div>';
      } else {
        html += '<div style="font-size:0.75rem;color:#888;">⏳ In progress...</div>';
      }
      
      if (data.rivals && data.rivals.length > 0) {
        html += '<div style="font-size:0.7rem;color:#ff6b6b;margin-top:2px;"> Rivals: ' + data.rivals.join(', ') + '</div>';
      }
      if (data.allies && data.allies.length > 0) {
        html += '<div style="font-size:0.7rem;color:#5fae3c;margin-top:2px;"> Allies: ' + data.allies.join(', ') + '</div>';
      }
      
      html += '</div>';
    });
    
    if (!hasActive) {
      html += '<div class="stat sub">No active parties with ambitions.</div>';
    }
    
    if (system.completedAmbitions && system.completedAmbitions.length > 0) {
      html += '<h3 style="margin-top:15px;"> Completed Ambitions</h3>';
      html += '<div style="max-height:120px;overflow-y:auto;">';
      system.completedAmbitions.slice(-10).reverse().forEach(function(c) {
        var p = E.getParty(c.party);
        html += '<div style="display:flex;justify-content:space-between;padding:3px 0;border-bottom:1px solid #222;font-size:0.8rem;">';
        html += '<span>' + (p ? p.short : c.party) + ': ' + c.ambition.name + '</span>';
        html += '<span style="color:#888;">Week ' + c.week + '</span>';
        html += '</div>';
      });
      html += '</div>';
    }
    
    html += '<div class="result-box" style="background:rgba(255,215,0,0.05);border:1px solid #ffd700;margin-top:15px;">';
    html += '<h3 style="color:#ffd700;">💡 Strategic Insights</h3>';
    html += '<ul style="font-size:0.85rem;color:#ddd;padding-left:20px;">';
    html += '<li>Parties with <b>15%+ support</b> become DOMINANT and challenge ZMP</li>';
    html += '<li>Watch for <b>rivalries</b> - parties that compete for the same voters</li>';
    html += '<li>Parties can <b>form alliances</b> to boost each other</li>';
    html += '<li><b>High competition</b> means more attacks on ZMP support</li>';
    html += '<li>You can <b>counter</b> by improving relations or absorbing parties</li>';
    html += '</ul>';
    html += '</div>';
    
    return html;
  }